package se.stadius.app.features.account

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import se.stadius.app.service.google.GoogleAccountInfo
import se.stadius.app.service.google.YOUTUBE_READONLY_SCOPE
import se.stadius.app.service.google.clearGoogleSession
import se.stadius.app.service.google.getGoogleAccessToken
import se.stadius.app.service.google.getGoogleAccountInfo
import se.stadius.app.service.google.saveGoogleSession

enum class GoogleAuthStatus {
    READY,
    PROCESSING,
    ERROR,
    SUCCESS
}

/**
 * Drives "Sign in with Google" for the account screen. A successful sign-in
 * also carries an OAuth access token for [YOUTUBE_READONLY_SCOPE], which
 * YouTubeStadiusService uses to make authenticated calls (e.g. the user's
 * own subscriptions) instead of only public, API-key-only ones.
 */
class GoogleAuthViewModel(application: Application) : AndroidViewModel(application) {
    var account: MutableLiveData<GoogleAccountInfo?> = MutableLiveData(null)
    var status: MutableLiveData<GoogleAuthStatus> = MutableLiveData(GoogleAuthStatus.READY)

    private fun client(context: Context): GoogleSignInClient {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
            .requestScopes(Scope(YOUTUBE_READONLY_SCOPE))
            .build()
        return GoogleSignIn.getClient(context, options)
    }

    fun signInIntent(context: Context): Intent = client(context).signInIntent

    /** Restores a previously saved session (see [saveGoogleSession]) on app start. */
    fun restoreSession(context: Context) {
        val info = getGoogleAccountInfo(context)
        if (info != null && getGoogleAccessToken(context) != null) {
            account.value = info
            status.value = GoogleAuthStatus.SUCCESS
        }
    }

    /** Call with the [Intent] returned by [signInIntent] once the sign-in activity finishes. */
    fun handleSignInResult(context: Context, data: Intent?) {
        status.value = GoogleAuthStatus.PROCESSING
        viewModelScope.launch {
            try {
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
                account.value = info
                status.value = GoogleAuthStatus.SUCCESS
            } catch (e: Exception) {
                status.value = GoogleAuthStatus.ERROR
            }
        }
    }

    fun signOut(context: Context) {
        client(context).signOut()
        clearGoogleSession(context)
        account.value = null
        status.value = GoogleAuthStatus.READY
    }
}
