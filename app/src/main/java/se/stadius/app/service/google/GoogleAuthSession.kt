package se.stadius.app.service.google

import android.content.Context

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
