package se.stadius.app.service.google

import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Requested so the app can call authenticated (per-user) YouTube Data API
// endpoints, e.g. subscriptions.list?mine=true, instead of only the public,
// API-key-only calls YouTubeStadiusService otherwise makes.
const val YOUTUBE_READONLY_SCOPE = "https://www.googleapis.com/auth/youtube.readonly"

data class GoogleAccountInfo(
    val email: String?,
    val displayName: String?,
    val photoUrl: String?
)

private const val PREFS_NAME = "google_auth"
private const val KEY_ACCESS_TOKEN = "access_token"
private const val KEY_EMAIL = "email"
private const val KEY_DISPLAY_NAME = "display_name"
private const val KEY_PHOTO_URL = "photo_url"

/** The OAuth access token for [YOUTUBE_READONLY_SCOPE], or null if not signed in. */
fun getGoogleAccessToken(context: Context): String? =
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_ACCESS_TOKEN, null)

fun getGoogleAccountInfo(context: Context): GoogleAccountInfo? {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val email = prefs.getString(KEY_EMAIL, null) ?: return null
    return GoogleAccountInfo(
        email = email,
        displayName = prefs.getString(KEY_DISPLAY_NAME, null),
        photoUrl = prefs.getString(KEY_PHOTO_URL, null)
    )
}

fun saveGoogleSession(context: Context, accessToken: String?, account: GoogleAccountInfo?) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    with(prefs.edit()) {
        if (accessToken != null && account != null) {
            putString(KEY_ACCESS_TOKEN, accessToken)
            putString(KEY_EMAIL, account.email)
            putString(KEY_DISPLAY_NAME, account.displayName)
            putString(KEY_PHOTO_URL, account.photoUrl)
        } else {
            remove(KEY_ACCESS_TOKEN)
            remove(KEY_EMAIL)
            remove(KEY_DISPLAY_NAME)
            remove(KEY_PHOTO_URL)
        }
        apply()
    }
}

fun clearGoogleSession(context: Context) = saveGoogleSession(context, null, null)

/** Google Sign-In, also requesting [YOUTUBE_READONLY_SCOPE]. */
fun googleSignInClient(context: Context): GoogleSignInClient {
    val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestEmail()
        .requestProfile()
        .requestScopes(Scope(YOUTUBE_READONLY_SCOPE))
        .build()
    return GoogleSignIn.getClient(context, options)
}

/**
 * Completes Google Sign-In with the result of [googleSignInClient]'s sign-in
 * intent: fetches an OAuth access token for [YOUTUBE_READONLY_SCOPE] and saves
 * the session (see [saveGoogleSession]). Throws if sign-in failed.
 */
suspend fun completeGoogleSignIn(context: Context, data: Intent?): GoogleAccountInfo {
    val signedInAccount = GoogleSignIn.getSignedInAccountFromIntent(data)
        .getResult(ApiException::class.java)
    val androidAccount = signedInAccount.account
        ?: throw IllegalStateException("Signed-in Google account has no underlying Android account")
    val token = withContext(Dispatchers.IO) {
        GoogleAuthUtil.getToken(context, androidAccount, "oauth2:$YOUTUBE_READONLY_SCOPE")
    }
    val info = GoogleAccountInfo(
        email = signedInAccount.email,
        displayName = signedInAccount.displayName,
        photoUrl = signedInAccount.photoUrl?.toString()
    )
    saveGoogleSession(context, token, info)
    return info
}

/** Signs out of Google and forgets the saved session. */
fun signOutOfGoogle(context: Context) {
    googleSignInClient(context).signOut()
    clearGoogleSession(context)
}
