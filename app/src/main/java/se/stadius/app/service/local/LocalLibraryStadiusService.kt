package se.stadius.app.service.local

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import se.stadius.app.AppDatabase
import se.stadius.app.models.*
import se.stadius.app.service.LibraryStadiusService
import se.stadius.app.service.PlaylistStadiusService
import java.util.concurrent.ConcurrentHashMap

/**
 * The user's library, kept on the device in the local Room database (see
 * AppDatabase). Resolve it through StadiusServices.library() so everyone
 * shares one instance (and so one write throttle).
 *
 * Watch/play history is stored here: players report their position through
 * [recordProgress]; UI reads it back with [observeWatchHistory].
 *
 * Favorites, follows and playlists aren't stored locally yet: the only
 * content service (YouTube) has no equivalent, so they read as empty, the
 * same as before the library was split out of it.
 */
class LocalLibraryStadiusService(context: Context) : LibraryStadiusService, PlaylistStadiusService {
    companion object {
        const val ID = "local"

        // Players report their position several times a second - only hit
        // the database this often per item, unless the caller forces a
        // write (on pause/stop/close, where the latest position must not be
        // lost).
        private const val SAVE_INTERVAL_MS = 5000L
    }

    override val id = ID
    override val name = "Library"

    private val appContext = context.applicationContext

    // Writes outlive whichever screen/activity reported the position, so
    // they can't be tied to a ViewModel or lifecycle scope.
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val lastSavedAt = ConcurrentHashMap<String, Long>()

    private fun watchHistoryDao() = AppDatabase.getInstance(appContext).watchHistoryDao()

    // ---------------------------------------------------------------------
    // Watch history
    // ---------------------------------------------------------------------

    override fun observeWatchHistory(uri: String): Flow<WatchHistoryEntry?> =
        watchHistoryDao().observeByUri(uri)

    override fun observeWatchHistory(): Flow<List<WatchHistoryEntry>> =
        watchHistoryDao().observeAll()

    override suspend fun getWatchHistory(uri: String): WatchHistoryEntry? =
        watchHistoryDao().getByUri(uri)

    override fun recordProgress(node: Node, position: Long, duration: Long, force: Boolean, isVideo: Boolean) {
        val uri = node.uri
        if (uri.isEmpty() || position < 0 || duration <= 0) return
        val now = System.currentTimeMillis()
        if (!force && now - (lastSavedAt[uri] ?: 0L) < SAVE_INTERVAL_MS) return
        lastSavedAt[uri] = now
        val entry = WatchHistoryEntry(
            uri = uri,
            name = node.name,
            type = node.type,
            slug = node.slug,
            imageUrl = node.imageUrl,
            isVideo = isVideo,
            position = position.coerceAtMost(duration),
            duration = duration,
            updatedAt = now
        )
        scope.launch {
            try {
                watchHistoryDao().upsert(entry)
            } catch (e: Exception) {
                Log.e("WatchHistory", "Couldn't save progress for $uri", e)
            }
        }
    }

    override fun removeFromWatchHistory(uri: String) {
        lastSavedAt.remove(uri)
        scope.launch { watchHistoryDao().deleteByUri(uri) }
    }

    override fun clearWatchHistory() {
        lastSavedAt.clear()
        scope.launch { watchHistoryDao().clear() }
    }

    // ---------------------------------------------------------------------
    // Not stored locally yet (see class docs).
    // ---------------------------------------------------------------------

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
