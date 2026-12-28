package se.stadius.app.features.broadcast

import android.content.Context
import android.content.Intent

/** Only Space Play broadcasts live (its LiveFlavor opens the camera); this flavor has no broadcaster. */
internal object LiveFlavor {
    const val available = false

    @Suppress("UNUSED_PARAMETER")
    fun broadcastIntent(context: Context, episodeId: String, title: String, streamUrl: String?): Intent? = null
}
