package se.stadius.app.service

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import se.stadius.app.models.*

/**
 * The user's library and saved state: favorites, followed shows, playlists
 * and watch/play history. The app's library is LocalLibraryStadiusService,
 * which keeps it on the device.
 */
interface LibraryStadiusService : StadiusService {
    suspend fun toggleFavoriteNode(uri: String): Favorite?
    suspend fun getFavoriteEpisodes(q: String): MutableList<Favorite>?

    suspend fun toggleFollowNode(uri: String): Follower?
    suspend fun getFollowingShows(q: String): MutableList<Follower>?

    suspend fun getPlaylist(id: String): Playlist?
    suspend fun getOwnPlaylists(): List<Playlist>?
    suspend fun createPlaylist(name: String, description: String): Playlist?
    suspend fun deletePlaylist(playlistId: String): Playlist?
    suspend fun addNodeToPlaylist(uri: String, playlistId: String, pos: Int): PlaylistEntry?

    // -----------------------------------------------------------------
    // Watch/play history. Optional: defaults to a library that doesn't
    // track playback (e.g. a remote one).
    // -----------------------------------------------------------------

    fun observeWatchHistory(uri: String): Flow<WatchHistoryEntry?> = flowOf(null)

    fun observeWatchHistory(): Flow<List<WatchHistoryEntry>> = flowOf(emptyList())

    suspend fun getWatchHistory(uri: String): WatchHistoryEntry? = null

    /**
     * Records that [node] has been played up to [position] out of [duration]
     * (both in milliseconds). Players call this several times a second, so
     * implementations may throttle writes unless [force] is set (on
     * pause/stop/close, where the latest position must not be lost).
     */
    fun recordProgress(node: Node, position: Long, duration: Long, force: Boolean = false, isVideo: Boolean = node.isVideo) {}

    fun removeFromWatchHistory(uri: String) {}

    fun clearWatchHistory() {}
}
