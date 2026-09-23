package se.stadius.app.service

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

/**
 * Common base of every Stadius service type.
 *
 * A service implements one or more capability interfaces derived from this
 * one - [ShowStadiusService], [LibraryStadiusService], [BrowseStadiusService],
 * [MusicStadiusService] and [SocialStadiusService] - and is resolved by its
 * [id] through [StadiusServices]. A single backend can implement several of
 * them (e.g. YouTubeStadiusService provides both shows and browsing).
 *
 * Account functions live here since they are shared by every capability.
 * They default to "no account system", so a service without one (like
 * YouTube, which uses Google Sign-In instead) doesn't have to stub them.
 */
interface StadiusService {
    /** Lower-case id the service is resolved by, e.g. "youtube". Also used in deep links. */
    val id: String

    /** Human readable name, e.g. "YouTube". */
    val name: String

    suspend fun login(username: String, password: String): String? = null
    suspend fun logout() {}
    suspend fun getMe(): User? = null
    suspend fun getCurrentUser(): User? = null
    suspend fun register(invitationCode: String, email: String, username: String, password: String) {}
    suspend fun resetPassword(email: String) {}
}

/**
 * The original, blocking service API (see WebStadiusService and
 * FirebaseStadiusService). Superseded by [StadiusService] and its capability
 * interfaces; kept only so those experimental implementations still compile.
 */
abstract class LegacyStadiusService {
    abstract fun getHub(id: String): CanvasObject?
    abstract fun login(username : String, password: String) : String?
    abstract fun getFavorites(q: String) : MutableList<Favorite>?
    abstract fun getShow(id: String, refresh : Boolean) : Show?
    abstract fun search(q: String, type: String?) : MutableList<Node>?
    abstract fun getEpisode(id: String, refresh : Boolean) : Episode?
    abstract fun toggleCreateFavorite(uri: String) : Favorite?
}
