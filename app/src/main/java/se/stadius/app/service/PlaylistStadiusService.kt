package se.stadius.app.service

import se.stadius.app.models.*

/**
 * Named playlists: the user's own, creating and deleting them, and adding
 * nodes (episodes, tracks...) to one. Split out from [LibraryStadiusService]
 * so a service can offer playlists without being a full library, and vice
 * versa - e.g. LocalLibraryStadiusService doesn't keep playlists on the
 * device (the only content service, YouTube, has no editable playlists of
 * its own), while a future music service could provide playlists without
 * also tracking favorites, follows or watch history.
 */
interface PlaylistStadiusService : StadiusService {
    suspend fun getPlaylist(id: String): Playlist?
    suspend fun getOwnPlaylists(): List<Playlist>?
    suspend fun createPlaylist(name: String, description: String): Playlist?
    suspend fun deletePlaylist(playlistId: String): Playlist?
    suspend fun addNodeToPlaylist(uri: String, playlistId: String, pos: Int): PlaylistEntry?
}
