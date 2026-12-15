package se.stadius.app.tv.cast

import android.app.Activity
import android.content.Intent
import android.os.Bundle

/**
 * Takes the Cast framework's LAUNCH and LOAD intents (see the spaceplay manifest) and hands them
 * to [TvCastReceiver], which opens the TV player or channel; it shows nothing itself.
 */
class CastLoadActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handle(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handle(intent)
    }

    private fun handle(intent: Intent) {
        if (!TvCastReceiver.handleIntent(intent) && intent.action == ACTION_LAUNCH) {
            // A launch with nothing to load yet: show the TV app's home.
            startActivity(Intent(this, se.stadius.app.tv.TvActivity::class.java))
        }
        finish()
    }

    private companion object {
        const val ACTION_LAUNCH = "com.google.android.gms.cast.tv.action.LAUNCH"
    }
}
