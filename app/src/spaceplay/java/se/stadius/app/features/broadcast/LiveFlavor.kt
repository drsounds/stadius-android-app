package se.stadius.app.features.broadcast

import android.content.Context
import android.content.Intent

/** Space Play broadcasts live episodes from the camera ([LiveBroadcastActivity]). */
internal object LiveFlavor {
    const val available = true

    fun broadcastIntent(context: Context, episodeId: String, title: String, streamUrl: String?): Intent? =
        LiveBroadcastActivity.intent(context, episodeId, title, streamUrl)
}
