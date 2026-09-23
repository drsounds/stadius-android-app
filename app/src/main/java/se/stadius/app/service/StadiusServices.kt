package se.stadius.app.service

import android.content.Context
import se.stadius.app.service.local.LocalLibraryStadiusService
import java.util.concurrent.ConcurrentHashMap

/**
 * Registry resolving [StadiusService]s by id.
 *
 * Each service is created once (with the application context) and shared,
 * so services can keep state such as HTTP clients or write throttling. Look
 * a service up by the capability you need - [show], [browse], [library],
 * [music], [social] - or generically with [resolve].
 *
 * Stadius' original backend ("Skyloft") went offline in 2026 along with the
 * company that hosted it; YouTube replaced it as the default content
 * service (see YouTubeStadiusService) and the user's library lives on the
 * device (see LocalLibraryStadiusService). Register more services in
 * [factories]; deep links name the service explicitly by id
 * (/service/<id>/..., see se.stadius.app.deeplink), everything else uses
 * the defaults.
 */
object StadiusServices {
    const val DEFAULT_ID = YouTubeStadiusService.ID
    const val DEFAULT_LIBRARY_ID = LocalLibraryStadiusService.ID

    private val factories: Map<String, (Context) -> StadiusService> = linkedMapOf(
        YouTubeStadiusService.ID to { context -> YouTubeStadiusService(context) },
        LocalLibraryStadiusService.ID to { context -> LocalLibraryStadiusService(context) }
    )

    private val instances = ConcurrentHashMap<String, StadiusService>()

    /** Ids of every registered service. */
    val ids: Set<String> get() = factories.keys

    /** The service registered as [id] (case-insensitive), or null if there is none. */
    fun get(context: Context, id: String): StadiusService? {
        val key = id.lowercase()
        val factory = factories[key] ?: return null
        return instances.getOrPut(key) { factory(context.applicationContext) }
    }

    /** The service registered as [id], if it implements [T]. */
    inline fun <reified T : StadiusService> resolve(context: Context, id: String): T? =
        get(context, id) as? T

    /** Every registered service implementing [T]. */
    inline fun <reified T : StadiusService> all(context: Context): List<T> =
        ids.mapNotNull { resolve<T>(context, it) }

    /** The show service [id], falling back to the default one if [id] is null or unknown. */
    fun show(context: Context, id: String? = null): ShowStadiusService =
        id?.let { resolve<ShowStadiusService>(context, it) }
            ?: checkNotNull(resolve<ShowStadiusService>(context, DEFAULT_ID))

    /** The browse service [id], falling back to the default one if [id] is null or unknown. */
    fun browse(context: Context, id: String? = null): BrowseStadiusService =
        id?.let { resolve<BrowseStadiusService>(context, it) }
            ?: checkNotNull(resolve<BrowseStadiusService>(context, DEFAULT_ID))

    /** The library service [id], falling back to the local library if [id] is null or unknown. */
    fun library(context: Context, id: String? = null): LibraryStadiusService =
        id?.let { resolve<LibraryStadiusService>(context, it) }
            ?: checkNotNull(resolve<LibraryStadiusService>(context, DEFAULT_LIBRARY_ID))

    /** The music service [id] (or the first one registered), or null if there is none. */
    fun music(context: Context, id: String? = null): MusicStadiusService? =
        if (id != null) resolve(context, id) else all<MusicStadiusService>(context).firstOrNull()

    /** The social service [id] (or the first one registered), or null if there is none. */
    fun social(context: Context, id: String? = null): SocialStadiusService? =
        if (id != null) resolve(context, id) else all<SocialStadiusService>(context).firstOrNull()

    /** The service handling the user's account (login/registration). */
    fun account(context: Context): StadiusService = checkNotNull(get(context, DEFAULT_ID))
}
