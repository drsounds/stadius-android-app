package se.stadius.app.service

import android.content.Context
import retrofit2.Callback
import se.stadius.app.models.*

data class User(
    val id: String,
    val username : String,
    val imageUrl: String
)

data class LoginResult(
    val user: User?
)

abstract class StadiusService {
    abstract fun getHub(id: String): CanvasObject?
    abstract fun login(username : String, password: String) : User?
    abstract fun getFavorites(q: String) : MutableList<Favorite>?
    abstract fun getShow(id: String, refresh : Boolean) : Show?
    abstract fun search(q: String, type: String?) : MutableList<Node>?
    abstract fun getEpisode(id: String, refresh : Boolean) : Episode?
    abstract fun toggleCreateFavorite(uri: String) : Favorite?
}

abstract class SuspendStadiusService {
    abstract suspend fun spiritualLogin() : Spirit?
    abstract suspend fun logout()
    abstract suspend fun getMe(): User?
    abstract suspend fun getSeasonById(id: String) : Season?
    abstract suspend fun getHub(id: String): Hub?
    abstract suspend fun login(username : String, password: String) : User?
    abstract suspend fun getFavorites(q: String) : MutableList<Favorite>?
    abstract suspend fun getShow(id: String, refresh : Boolean) : Show?
    abstract suspend fun search(q: String, type: String?) : SearchResult?
    abstract suspend fun getEpisode(id: String, refresh : Boolean) : Episode?
    abstract suspend fun addToFavorites(uri: String) : Favorite?
    abstract suspend fun removeFromFavorites(uri: String) : Favorite?
    abstract suspend fun follow(uri: String) : Follower?
    abstract suspend fun unfollow(uri: String) : Follower?
    abstract suspend fun addNodeToPlaylist(uri: String, position: Int, playlistId: String, spiritId: String) : PlaylistEntry?
    abstract suspend fun removeNodeFromPlaylist(id: String, spiritId: String) : PlaylistEntry?
    abstract suspend fun getPublisherById(id: String) : Publisher?
    abstract suspend fun getEnclosure(id: String) : Enclosure?
}