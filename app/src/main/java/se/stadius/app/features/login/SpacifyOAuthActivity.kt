package se.stadius.app.features.login

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import se.stadius.app.service.spacify.SpacifyAuth

/**
 * Runs a Spacify sign-in for SpacifyStadiusService.signInIntent(), so it
 * fits Settings' launch-for-result sign-in flow like Google Sign-In does:
 * opens Spacify's OAuth consent page in the browser, then finishes with the
 * redirect (spaceplay://oauth/callback?code=...&state=...) as its result's
 * data, which SpacifyStadiusService.completeSignIn() trades for tokens.
 *
 * The browser hands the redirect to [SpacifyOAuthRedirectActivity], which
 * brings this activity back to the front with it. Coming back without one
 * (the user closed the browser) cancels the sign-in.
 */
class SpacifyOAuthActivity : Activity() {
    private var browserOpened = false

    // The first resume comes straight after opening the browser; only a
    // later one means the user came back.
    private var hasResumedOnce = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        browserOpened = savedInstanceState?.getBoolean(KEY_BROWSER_OPENED) ?: false
        hasResumedOnce = browserOpened
        if (handleRedirect(intent)) return
        if (!browserOpened) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, SpacifyAuth.beginAuthorization(this)))
                browserOpened = true
            } catch (e: ActivityNotFoundException) {
                setResult(RESULT_CANCELED)
                finish()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleRedirect(intent)
    }

    override fun onResume() {
        super.onResume()
        // Back from the browser without a redirect: the user gave up.
        if (browserOpened && intent?.data == null && !isFinishing && hasResumedOnce) {
            setResult(RESULT_CANCELED)
            finish()
        }
        hasResumedOnce = true
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_BROWSER_OPENED, browserOpened)
    }

    private fun handleRedirect(intent: Intent?): Boolean {
        val data = intent?.data ?: return false
        setResult(RESULT_OK, Intent().setData(data))
        finish()
        return true
    }

    companion object {
        private const val KEY_BROWSER_OPENED = "browser_opened"
    }
}

/**
 * Receives Spacify's OAuth redirect (spaceplay://oauth/callback) from the
 * browser and passes it to the waiting [SpacifyOAuthActivity].
 */
class SpacifyOAuthRedirectActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startActivity(
            Intent(this, SpacifyOAuthActivity::class.java)
                .setData(intent?.data)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        )
        finish()
    }
}
