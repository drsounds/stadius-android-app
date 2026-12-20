package se.stadius.app.service.spacify

import android.content.Context
import android.net.Uri
import android.util.Base64
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import se.stadius.app.BuildConfig
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Signing in to Spacify through its app API's OAuth 2 (authorization code
 * with PKCE, no client secret), the way Spacify's HTML5 apps do - see
 * docs/app-api.md in drsounds/spacify. Signing in is optional: signed out,
 * Space Play still plays every public program.
 *
 * The authorize request goes to the app API, which forwards it to the consent
 * page at app.spacify.se/oauth/authorize; the user signs in there if they
 * aren't, allows the app, and is sent back to [SpacifyConfig.redirectUri]
 * (spaceplay://oauth/callback), which SpacifyOAuthRedirectActivity receives.
 *
 * Tokens are opaque (gat_...): an access token lasts an hour and is renewed
 * with the refresh token (90 days). They are kept in this app's private
 * SharedPreferences.
 */
object SpacifyAuth {
    /**
     * The scopes Space Play asks for: who the user is, reading their shows and
     * videos, managing them (creating, editing and deleting shows, seasons,
     * episodes and videos, and their images) and uploading videos.
     */
    const val SCOPES = "profile entities:read entities:write videos:write"

    /** Uploading videos (the content app's create_video_upload/register_video functions). */
    const val SCOPE_VIDEOS_WRITE = "videos:write"

    /** Managing shows, seasons, episodes and videos (the app API's /entities, attach_video, set_cover, ...). */
    const val SCOPE_ENTITIES_WRITE = "entities:write"

    private const val PREFS = "spacify_auth"
    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_REFRESH_TOKEN = "refresh_token"
    private const val KEY_EXPIRES_AT = "expires_at"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_SCOPE = "scope"
    private const val KEY_PENDING_STATE = "pending_state"
    private const val KEY_PENDING_VERIFIER = "pending_verifier"

    private val refreshLock = Mutex()

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Whether this build can sign in at all (it was built with an OAuth client id). */
    val isConfigured: Boolean get() = SpacifyConfig.oauthClientId.isNotBlank()

    fun isSignedIn(context: Context): Boolean = prefs(context).getString(KEY_REFRESH_TOKEN, null) != null ||
        prefs(context).getString(KEY_ACCESS_TOKEN, null) != null

    fun userId(context: Context): String? = prefs(context).getString(KEY_USER_ID, null)

    /**
     * Whether the signed-in user allowed [scope]. Sign-ins from before a scope was
     * asked for (no granted scopes stored) don't have it: they sign in again.
     */
    fun hasScope(context: Context, scope: String): Boolean =
        prefs(context).getString(KEY_SCOPE, null)?.split(' ')?.contains(scope) == true

    /** Forgets the granted scopes, e.g. after the server refused one, so the app asks to sign in again. */
    fun forgetScopes(context: Context) {
        prefs(context).edit().remove(KEY_SCOPE).apply()
    }

    fun setUserId(context: Context, id: String) {
        prefs(context).edit().putString(KEY_USER_ID, id).apply()
    }

    /**
     * Starts a sign-in: remembers a fresh state and PKCE verifier and returns
     * the authorize URL to open in the browser.
     */
    fun beginAuthorization(context: Context): Uri {
        val state = randomToken(16)
        val verifier = randomToken(48)
        prefs(context).edit()
            .putString(KEY_PENDING_STATE, state)
            .putString(KEY_PENDING_VERIFIER, verifier)
            .apply()
        return Uri.parse("${SpacifyConfig.appApiUrl}/oauth/authorize").buildUpon()
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("client_id", SpacifyConfig.oauthClientId)
            .appendQueryParameter("redirect_uri", SpacifyConfig.redirectUri)
            .appendQueryParameter("scope", SCOPES)
            .appendQueryParameter("state", state)
            .appendQueryParameter("code_challenge", codeChallenge(verifier))
            .appendQueryParameter("code_challenge_method", "S256")
            .build()
    }

    /**
     * Finishes a sign-in with the redirect [callback] (spaceplay://oauth/callback?code=...&state=...):
     * checks the state and trades the code for tokens. Returns false if it was
     * refused, cancelled or doesn't belong to the sign-in in progress.
     */
    suspend fun completeAuthorization(context: Context, http: OkHttpClient, callback: Uri?): Boolean {
        val prefs = prefs(context)
        val expectedState = prefs.getString(KEY_PENDING_STATE, null)
        val verifier = prefs.getString(KEY_PENDING_VERIFIER, null)
        prefs.edit().remove(KEY_PENDING_STATE).remove(KEY_PENDING_VERIFIER).apply()
        if (callback == null || expectedState == null || verifier == null) return false
        if (callback.getQueryParameter("state") != expectedState) return false
        val code = callback.getQueryParameter("code") ?: return false

        val body = FormBody.Builder()
            .add("grant_type", "authorization_code")
            .add("code", code)
            .add("redirect_uri", SpacifyConfig.redirectUri)
            .add("client_id", SpacifyConfig.oauthClientId)
            .add("code_verifier", verifier)
            .build()
        val tokens = postToken(http, body) ?: return false
        store(context, tokens)
        return true
    }

    /** A valid access token, renewing it first if it has (nearly) expired; null when signed out. */
    suspend fun accessToken(context: Context, http: OkHttpClient, forceRefresh: Boolean = false): String? =
        refreshLock.withLock {
            val prefs = prefs(context)
            val token = prefs.getString(KEY_ACCESS_TOKEN, null)
            val expiresAt = prefs.getLong(KEY_EXPIRES_AT, 0L)
            if (!forceRefresh && token != null && System.currentTimeMillis() < expiresAt - 60_000) {
                return@withLock token
            }
            val refreshToken = prefs.getString(KEY_REFRESH_TOKEN, null) ?: return@withLock null
            val body = FormBody.Builder()
                .add("grant_type", "refresh_token")
                .add("refresh_token", refreshToken)
                .add("client_id", SpacifyConfig.oauthClientId)
                .build()
            val tokens = postToken(http, body)
            if (tokens == null) {
                // The refresh token was revoked or expired: signed out.
                signOut(context)
                return@withLock null
            }
            store(context, tokens)
            tokens.get("access_token")?.asString
        }

    fun signOut(context: Context) {
        prefs(context).edit().clear().apply()
        SpacifySites.clear(context)
    }

    private suspend fun postToken(http: OkHttpClient, body: FormBody): JsonObject? = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder().url("${SpacifyConfig.appApiUrl}/oauth/token").post(body).build()
            http.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val json = JsonParser.parseString(response.body?.string() ?: "").asJsonObject
                json.takeIf { it.has("access_token") }
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun store(context: Context, tokens: JsonObject) {
        val expiresIn = tokens.get("expires_in")?.takeIf { it.isJsonPrimitive }?.asLong ?: 3600L
        val edit = prefs(context).edit()
            .putString(KEY_ACCESS_TOKEN, tokens.get("access_token").asString)
            .putLong(KEY_EXPIRES_AT, System.currentTimeMillis() + expiresIn * 1000)
        tokens.get("refresh_token")?.takeIf { it.isJsonPrimitive }?.let { edit.putString(KEY_REFRESH_TOKEN, it.asString) }
        // The scopes the user allowed (RFC 6749 5.1); without one, the ones asked for.
        val scope = tokens.get("scope")?.takeIf { it.isJsonPrimitive }?.asString ?: SCOPES
        edit.putString(KEY_SCOPE, scope)
        edit.apply()
    }

    private fun randomToken(bytes: Int): String {
        val buffer = ByteArray(bytes)
        SecureRandom().nextBytes(buffer)
        return base64Url(buffer)
    }

    private fun codeChallenge(verifier: String): String =
        base64Url(MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII)))

    private fun base64Url(bytes: ByteArray): String =
        Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
}
