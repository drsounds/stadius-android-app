package se.stadius.app.service

import android.content.Context
import se.stadius.app.BuildConfig
import se.stadius.app.models.*
import se.stadius.app.plugin.PluginManager
import se.stadius.app.service.firestore.FirebaseStadiusService
import se.stadius.app.service.firestore.FirestorePlaylistStadiusService
import se.stadius.app.service.local.LocalLibraryStadiusService
import se.stadius.app.service.local.LocalPlaylistStadiusService

/**
 * Registry of every [StadiusService], resolving them by id.
 *
 * Services are contributed by plugins (see [PluginManager]): the built-in
 * ones (YouTube, the local library) and plugins installed as separate
 * Android apps. Plugins register their services when activated and are
 * removed again when deactivated, so the set of services changes at runtime.
 * Look a service up by the capability you need - [show], [browse],
 * [library], [playlist], [music], [social] - or generically with [resolve];
 * callers ask for a capability, never a particular vendor.
 *
 * The user can also enable or disable each registered service in Settings
 * (see [setEnabled]). A disabled service is skipped when resolving: lookups
 * fall back to another enabled service of the same type, and if there is
 * none, to [NoStadiusService], so screens show nothing instead of crashing.
 *
 * Deep links name a service explicitly by id (/service/<id>/..., see
 * se.stadius.app.deeplink); everything else uses the defaults.
 */
object StadiusServices {
    /**
     * The built-in service that provides shows, browsing and the account,
     * per product flavor: YouTube in Stadius, Spacify in Space Play (see
     * BuildConfig.CONTENT_SERVICE_ID in app/build.gradle and BuiltinPlugins).
     */
    const val DEFAULT_ID = BuildConfig.CONTENT_SERVICE_ID
    const val DEFAULT_LIBRARY_ID = LocalLibraryStadiusService.ID
    const val DEFAULT_PLAYLIST_ID = FirestorePlaylistStadiusService.ID
    const val DEFAULT_HUB_ID = FirebaseStadiusService.ID

    private const val PREFS_NAME = "stadius_services"

    // In registration order, which is the order Settings lists them in.
    private val services = LinkedHashMap<String, StadiusService>()

    /**
     * Adds [service]. Only plugins register services, through their
     * PluginContext, so that deactivating the plugin removes them again.
     */
    internal fun register(service: StadiusService) {
        synchronized(services) {
            val key = service.id.lowercase()
            check(key !in services) { "A service with id ${service.id} is already registered" }
            services[key] = service
        }
        service.onCreate()
    }

    internal fun unregister(service: StadiusService) {
        val removed = synchronized(services) {
            services.remove(service.id.lowercase(), service)
        }
        if (removed) service.onDestroy()
    }

    /** Ids of every registered service, enabled or not. */
    fun ids(context: Context): List<String> {
        PluginManager.start(context)
        return synchronized(services) { services.keys.toList() }
    }

    /**
     * The service registered as [id] (case-insensitive), whether or not it's
     * enabled, or null if there is none. Use [resolve] or the capability
     * lookups to get a service to load content from.
     */
    fun get(context: Context, id: String): StadiusService? {
        PluginManager.start(context)
        return synchronized(services) { services[id.lowercase()] }
    }

    /** Every registered service, enabled or not, in registration order (for Settings). */
    fun registered(context: Context): List<StadiusService> = ids(context).mapNotNull { get(context, it) }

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
        ids(context).mapNotNull { resolve<T>(context, it) }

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

    /**
     * The playlist service [id], falling back to the default cloud playlist
     * storage (see FirestorePlaylistStadiusService) if [id] is null, unknown
     * or disabled, then to any other enabled playlist service (e.g.
     * LocalPlaylistStadiusService, kept on-device).
     */
    fun playlist(context: Context, id: String? = null): PlaylistStadiusService =
        id?.let { resolve<PlaylistStadiusService>(context, it) }
            ?: resolve<PlaylistStadiusService>(context, DEFAULT_PLAYLIST_ID)
            ?: all<PlaylistStadiusService>(context).firstOrNull()
            ?: NoStadiusService

    /**
     * The browse service that owns the signed-in user's own hubs (see
     * [BrowseStadiusService]'s CRUD methods): the Firebase-backed default
     * (FirebaseStadiusService) if [id] is null, unknown or disabled, then any
     * other enabled [BrowseStadiusService]. Distinct from [browse], whose
     * default (YouTube) only ever curates hubs, never owns editable ones.
     */
    fun hub(context: Context, id: String? = null): BrowseStadiusService =
        id?.let { resolve<BrowseStadiusService>(context, it) }
            ?: resolve<BrowseStadiusService>(context, DEFAULT_HUB_ID)
            ?: all<BrowseStadiusService>(context).firstOrNull()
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
object NoStadiusService :
    ShowStadiusService, BrowseStadiusService, LibraryStadiusService, PlaylistStadiusService {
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
    override suspend fun updatePlaylist(playlistId: String, name: String, description: String): Playlist? = null
    override suspend fun removeEntryFromPlaylist(playlistId: String, entryId: String): Boolean = false
    override suspend fun moveEntry(playlistId: String, entryId: String, toPosition: Int): Boolean = false
    override suspend fun reorderEntries(playlistId: String, orderedEntryIds: List<String>): Boolean = false
}
