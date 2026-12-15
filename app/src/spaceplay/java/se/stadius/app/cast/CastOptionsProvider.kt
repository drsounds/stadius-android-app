package se.stadius.app.cast

import android.content.Context
import com.google.android.gms.cast.CastMediaControlIntent
import com.google.android.gms.cast.LaunchOptions
import com.google.android.gms.cast.framework.CastOptions
import com.google.android.gms.cast.framework.OptionsProvider
import com.google.android.gms.cast.framework.SessionProvider
import com.google.android.gms.cast.framework.media.CastMediaOptions
import com.google.android.gms.cast.framework.media.NotificationOptions
import se.stadius.app.BuildConfig

/**
 * Space Play's Cast options (named in the spaceplay manifest's OPTIONS_PROVIDER_CLASS_NAME).
 *
 * Space Play casts to its own receiver app, BuildConfig.CAST_RECEIVER_APP_ID: a Custom Receiver
 * (spacify's public/cast-receiver.html, the Cast Application Framework's own player, since what
 * Space Play casts are plain HLS streams from Mux and files from Spacify's storage) with the
 * Android TV app added in the Cast Developer Console. Launched "Android receiver compatible", a
 * Google TV / Android TV with Space Play installed opens the TV app instead (Cast Connect,
 * se.stadius.app.tv.cast.TvCastReceiver). Without an id the build casts to Google's Default
 * Media Receiver, which plays the same streams on every Cast device but never opens the TV app.
 *
 * The media notification and lock screen controls open the expanded controller
 * ([ExpandedControlsActivity]).
 */
class CastOptionsProvider : OptionsProvider {
    override fun getCastOptions(context: Context): CastOptions {
        val notificationOptions = NotificationOptions.Builder()
            .setTargetActivityClassName(ExpandedControlsActivity::class.java.name)
            .build()
        val mediaOptions = CastMediaOptions.Builder()
            .setNotificationOptions(notificationOptions)
            .setExpandedControllerActivityClassName(ExpandedControlsActivity::class.java.name)
            .build()
        val receiverId = BuildConfig.CAST_RECEIVER_APP_ID.takeIf { it.isNotBlank() }
        return CastOptions.Builder()
            .setReceiverApplicationId(receiverId ?: CastMediaControlIntent.DEFAULT_MEDIA_RECEIVER_APPLICATION_ID)
            .setLaunchOptions(LaunchOptions.Builder().setAndroidReceiverCompatible(receiverId != null).build())
            .setCastMediaOptions(mediaOptions)
            .setResumeSavedSession(true)
            .setStopReceiverApplicationWhenEndingSession(true)
            .build()
    }

    override fun getAdditionalSessionProviders(context: Context): List<SessionProvider>? = null
}
