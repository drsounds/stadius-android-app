package se.stadius.app.service

import android.content.Context
import se.stadius.app.models.*

data class User(
    val id: String,
    val slug: String,
    val username : String,
    val imageUrl: String
)

data class UserSession(
    val user: User,
    val token: String
)

data class LoginResult(
    val session: UserSession
)

abstract class StadiusService {
    abstract fun getHub(id: String): CanvasObject?
    abstract fun login(username : String, password: String) : String?
    abstract fun getFavorites(q: String) : MutableList<Favorite>?
    abstract fun getShow(id: String, refresh : Boolean) : Show?
    abstract fun search(q: String, type: String?) : MutableList<Node>?
    abstract fun getEpisode(id: String, refresh : Boolean) : Episode?
    abstract fun toggleCreateFavorite(uri: String) : Favorite?
}

abstract class SuspendStadiusService {
    abstract suspend fun logout()
    abstract suspend fun getMe(): User?
    abstract suspend fun getSeasonById(id: String) : Season?
    abstract suspend fun getHub(id: String): Hub?
    abstract suspend fun login(username : String, password: String) : String?
    abstract suspend fun getCurrentUser() : User?
    abstract suspend fun getShow(id: String, refresh : Boolean) : Show?
    abstract suspend fun search(q: String, type: String?) : SearchResult?
    abstract suspend fun getEpisode(id: String, refresh : Boolean) : Episode?
    abstract suspend fun getPublisherById(id: String) : Publisher?
    abstract suspend fun getEnclosure(id: String) : Enclosure?
    abstract suspend fun toggleFollowNode(uri: String) : Follower?
    abstract suspend fun getSegment(id: String): Segment?
    abstract suspend fun toggleFavoriteNode(uri: String) : Favorite?
    abstract suspend fun getFavoriteEpisodes(q: String): MutableList<Favorite>?
    abstract suspend fun getFollowingShows(q: String): MutableList<Follower>?
    abstract suspend fun getPlaylist(id: String): Playlist?
    abstract suspend fun getBook(id: String): Book?
    abstract suspend fun generateAudiobook(language: String, name: String, description: String, text: String): Book?
    abstract suspend fun createSegmentFromPosition(episodeId: String, name: String, pos: Long, duration: Long) : Segment?
    abstract suspend fun getCategory(id: String): Category?
    abstract suspend fun getCategories() : List<Category>?
    abstract suspend fun getOwnPlaylists() : List<Playlist>?
    abstract suspend fun addNodeToPlaylist(uri: String, playlistId: String, pos : Int) : PlaylistEntry?
    abstract suspend fun deletePlaylist(playlistId: String) : Playlist?
    abstract suspend fun createPlaylist(name: String, description: String): Playlist?
    abstract suspend fun registerShowFeed(url: String): Show?
    abstract suspend fun registerStream(uri: String): Stream?
    abstract suspend fun getRelease(id: String): Release?
    abstract suspend fun getTrack(id: String): Track?
    abstract suspend fun resetPassword(email: String)
    abstract suspend fun register(invitationCode : String, email: String, username: String, password: String)
    abstract suspend fun getPublisher(id: String): Publisher?
    abstract suspend fun getDiscover(uriString: String, context : Context) : Discover?
}