package se.stadius.app.service

import android.content.Context
import se.stadius.app.models.*
import se.stadius.app.service.local.LocalLibraryStadiusService
import java.util.concurrent.ConcurrentHashMap

/**
 * Registry of every [StadiusService] implementation, resolving them by id.
 *
 * Each service is created once (with the application context) and shared,
 * so services can keep state such as HTTP clients or write throttling. Look
 * a service up by the capability you need - [show], [browse], [library],
 * [music], [social] - or generically with [resolve].
 *
 * The user can enable or disable each registered service in Settings (see
 * [setEnabled]). A disabled service is skipped when resolving: lookups fall
 * back to another enabled service of the same type, and if there is none,
 * to [NoStadiusService], so screens show nothing instead of crashing.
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

    private const val PREFS_NAME = "stadius_services"

    private val factories: Map<String, (Context) -> StadiusService> = linkedMapOf(
        YouTubeStadiusService.ID to { context -> YouTubeStadiusService(context) },
        LocalLibraryStadiusService.ID to { context -> LocalLibraryStadiusService(context) }
    )

    private val instances = ConcurrentHashMap<String, StadiusService>()

    /** Ids of every registered service, enabled or not. */
    val ids: Set<String> get() = factories.keys

    /**
     * The service registered as [id] (case-insensitive), whether or not it's
     * enabled, or null if there is none. Use [resolve] or the capability
     * lookups to get a service to load content from.
     */
    fun get(context: Context, id: String): StadiusService? {
        val key = id.lowercase()
        val factory = factories[key] ?: return null
        return instances.getOrPut(key) { factory(context.applicationContext) }
    }

    /** Every registered service, enabled or not, in registration order (for Settings). */
    fun registered(context: Context): List<StadiusService> = ids.mapNotNull { get(context, it) }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Whether the user has the service [id] enabled. Services are enabled until disabled. */
    fun isEnabled(context: Context, id: String): Boolean =
        prefs(context).getBoolean("enabled:${id.lowercase()}", true)

    fun setEnabled(context: Context, id: String, enabled: Boolean) {
        prefs(context).edit().putBoolean("enabled:${id.lowercase()}", enabled).apply()
    }

    /** The service registered as [id], if it's enabled and implements [T]. */
    inline fun <reified T : StadiusService> resolve(context: Context, id: String): T? =
        get(context, id)?.takeIf { isEnabled(context, it.id) } as? T

    /** Every enabled service implementing [T]. */
    inline fun <reified T : StadiusService> all(context: Context): List<T> =
        ids.mapNotNull { resolve<T>(context, it) }

    /**
     * The show service [id], falling back to the default one if [id] is null,
     * unknown or disabled, then to any enabled show service.
     */
    fun show(context: Context, id: String? = null): ShowStadiusService =
        id?.let { resolve<ShowStadiusService>(context, it) }
            ?: resolve<ShowStadiusService>(context, DEFAULT_ID)
            ?: all<ShowStadiusService>(context).firstOrNull()
            ?: NoStadiusService

    /**
     * The browse service [id], falling back to the default one if [id] is
     * null, unknown or disabled, then to any enabled browse service.
     */
    fun browse(context: Context, id: String? = null): BrowseStadiusService =
        id?.let { resolve<BrowseStadiusService>(context, it) }
            ?: resolve<BrowseStadiusService>(context, DEFAULT_ID)
            ?: all<BrowseStadiusService>(context).firstOrNull()
            ?: NoStadiusService

    /**
     * The library service [id], falling back to the local library if [id] is
     * null, unknown or disabled, then to any enabled library service.
     */
    fun library(context: Context, id: String? = null): LibraryStadiusService =
        id?.let { resolve<LibraryStadiusService>(context, it) }
            ?: resolve<LibraryStadiusService>(context, DEFAULT_LIBRARY_ID)
            ?: all<LibraryStadiusService>(context).firstOrNull()
            ?: NoStadiusService

    /** The music service [id] (or the first enabled one), or null if there is none. */
    fun music(context: Context, id: String? = null): MusicStadiusService? =
        if (id != null) resolve(context, id) else all<MusicStadiusService>(context).firstOrNull()

    /** The social service [id] (or the first enabled one), or null if there is none. */
    fun social(context: Context, id: String? = null): SocialStadiusService? =
        if (id != null) resolve(context, id) else all<SocialStadiusService>(context).firstOrNull()

    /** The service handling the app-wide Stadius account (login/registration screens). */
    fun account(context: Context): StadiusService = checkNotNull(get(context, DEFAULT_ID))
}

/**
 * Stands in for a capability when every service providing it is disabled:
 * loads nothing and saves nothing.
 */
object NoStadiusService : ShowStadiusService, BrowseStadiusService, LibraryStadiusService {
    override val id = "none"
    override val name = "None"

    override suspend fun getShow(id: String, refresh: Boolean): Show? = null
    override suspend fun getSeasonById(id: String): Season? = null
    override suspend fun getEpisode(id: String, refresh: Boolean): Episode? = null
    override suspend fun getEnclosure(id: String): Enclosure? = null

    override suspend fun getHub(id: String): Hub? = null
    override suspend fun search(q: String, type: String?): SearchResult? = null

    override suspend fun toggleFavoriteNode(uri: String): Favorite? = null
    override suspend fun getFavoriteEpisodes(q: String): MutableList<Favorite>? = mutableListOf()
    override suspend fun toggleFollowNode(uri: String): Follower? = null
    override suspend fun getFollowingShows(q: String): MutableList<Follower>? = mutableListOf()
    override suspend fun getPlaylist(id: String): Playlist? = null
    override suspend fun getOwnPlaylists(): List<Playlist>? = emptyList()
    override suspend fun createPlaylist(name: String, description: String): Playlist? = null
    override suspend fun deletePlaylist(playlistId: String): Playlist? = null
    override suspend fun addNodeToPlaylist(uri: String, playlistId: String, pos: Int): PlaylistEntry? = null
}
