package se.stadius.app.service

import android.content.Intent
import androidx.annotation.StringRes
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

/** How the user signs in to a [StadiusService] (see the Services section in Settings). */
enum class StadiusAuthMethod {
    /** The service has no accounts. */
    NONE,

    /** Username and password, through [StadiusService.login]. */
    PASSWORD,

    /**
     * An external sign-in activity (e.g. Google Sign-In): launch
     * [StadiusService.signInIntent] and hand its result to
     * [StadiusService.completeSignIn].
     */
    EXTERNAL
}

/**
 * Common base of every Stadius service type.
 *
 * A service implements one or more capability interfaces derived from this
 * one - [ShowStadiusService], [LibraryStadiusService], [BrowseStadiusService],
 * [MusicStadiusService] and [SocialStadiusService] - and is resolved by its
 * [id] through [StadiusServices]. Services are contributed by plugins (see
 * se.stadius.app.plugin.Plugin), built in or installed as separate apps. A single backend can implement several of
 * them (e.g. YouTubeStadiusService provides both shows and browsing).
 *
 * Account functions live here since they are shared by every capability.
 * They default to "no account system" ([StadiusAuthMethod.NONE]), so a
 * service without one doesn't have to stub them. Each service keeps its own
 * session: the user signs in to every service separately from Settings.
 */
interface StadiusService {
    /** Lower-case id the service is resolved by, e.g. "youtube". Also used in deep links. */
    val id: String

    /** Human readable name, e.g. "YouTube". */
    val name: String

    /** Called when the service is registered, i.e. its plugin was activated. */
    fun onCreate() {}

    /** Called when the service is unregistered, i.e. its plugin was deactivated or removed. */
    fun onDestroy() {}

    /** How the user signs in to this service. */
    val authMethod: StadiusAuthMethod get() = StadiusAuthMethod.NONE

    /** Optional note shown in Settings once signed in, e.g. what signing in unlocks. */
    @get:StringRes
    val signedInNote: Int? get() = null

    /** For [StadiusAuthMethod.PASSWORD]: signs in, returning the session token or null if it failed. */
    suspend fun login(username: String, password: String): String? = null

    /** For [StadiusAuthMethod.EXTERNAL]: the activity to launch to sign in. */
    fun signInIntent(): Intent? = null

    /**
     * For [StadiusAuthMethod.EXTERNAL]: completes sign-in with the result of
     * the [signInIntent] activity, returning the signed in user or null if it
     * failed.
     */
    suspend fun completeSignIn(data: Intent?): User? = null

    suspend fun logout() {}
    suspend fun getMe(): User? = null

    /** The user signed in to this service, or null. */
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
