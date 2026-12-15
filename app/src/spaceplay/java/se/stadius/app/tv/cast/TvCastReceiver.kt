package se.stadius.app.tv.cast

import android.content.Context
import android.content.pm.PackageManager
import android.support.v4.media.session.MediaSessionCompat
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.android.gms.cast.MediaError
import com.google.android.gms.cast.MediaLoadRequestData
import com.google.android.gms.cast.tv.CastReceiverContext
import com.google.android.gms.cast.tv.media.MediaException
import com.google.android.gms.cast.tv.media.MediaLoadCommandCallback
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import se.stadius.app.tv.TvLiveActivity
import se.stadius.app.tv.TvPlayerActivity

/**
 * The Android TV app as a Cast receiver (Cast Connect). When a phone casts to a Google TV or
 * Android TV that has Space Play installed (and the sender's receiver app has the TV app added in
 * the Cast Developer Console, see CastOptionsProvider), the TV opens this app instead of a web
 * receiver and hands it the phone's load request:
 *
 * - an episode or video (MediaInfo.contentId `stadius:episode:<id>`, what the phone's
 *   SpacePlayCast sends) plays in [TvPlayerActivity] from the phone's position, resolved the same
 *   way the TV app's own browsing does, so the publish window holds here too;
 * - a live channel (custom data `spaceplayChannel`) tunes [TvLiveActivity] in to it, the TV app's
 *   own channel player, rather than playing the phone's queue.
 *
 * The player's media session is the receiver's state ([setSession]), so the phone's controls
 * (play/pause, seek, its mini and expanded controller) drive the TV app's ExoPlayer.
 *
 * Only on TVs: on a phone this does nothing ([init] checks for Leanback).
 */
object TvCastReceiver {
    private const val TAG = "TvCastReceiver"
    private const val CONTENT_PREFIX = "stadius:episode:"
    private const val CUSTOM_CHANNEL = "spaceplayChannel"

    private var started = false
    private lateinit var app: Context

    fun isTv(context: Context): Boolean =
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)

    /** Called from SpacePlayApplication.onCreate(): runs the receiver while the app's process is in the foreground. */
    fun init(context: Context) {
        if (!isTv(context)) return
        app = context.applicationContext
        try {
            CastReceiverContext.initInstance(app)
        } catch (e: Exception) {
            // No (or too old) Google Play services on this TV: no casting to it.
            Log.w(TAG, "Cast receiver isn't available", e)
            return
        }
        started = true
        CastReceiverContext.getInstance().mediaManager.setMediaLoadCommandCallback(LoadCallback)
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) = CastReceiverContext.getInstance().start()
            override fun onStop(owner: LifecycleOwner) = CastReceiverContext.getInstance().stop()
        })
    }

    /** Hands a LOAD intent from the Cast framework to the receiver; false if it wasn't one. */
    fun handleIntent(intent: android.content.Intent): Boolean {
        if (!started) return false
        return CastReceiverContext.getInstance().mediaManager.onNewIntent(intent)
    }

    /** The playing media session (or null once it's gone), which senders see and control. */
    fun setSession(token: MediaSessionCompat.Token?) {
        if (!started) return
        CastReceiverContext.getInstance().mediaManager.setSessionCompatToken(token)
    }

    private object LoadCallback : MediaLoadCommandCallback() {
        override fun onLoad(senderId: String?, request: MediaLoadRequestData): Task<MediaLoadRequestData> {
            val mediaManager = CastReceiverContext.getInstance().mediaManager
            val info = request.mediaInfo ?: request.queueData?.items?.firstOrNull()?.media
            val channel = request.customData?.optString(CUSTOM_CHANNEL)?.takeIf { it.isNotBlank() }
                ?: info?.customData?.optString(CUSTOM_CHANNEL)?.takeIf { it.isNotBlank() }
            if (channel != null) {
                TvLiveActivity.openCast(app, channel, request.queueData?.name)
                mediaManager.setDataFromLoad(request)
                return Tasks.forResult(request)
            }
            val episodeId = info?.contentId?.takeIf { it.startsWith(CONTENT_PREFIX) }?.removePrefix(CONTENT_PREFIX)
                ?: return Tasks.forException(
                    MediaException(MediaError.Builder().setReason(MediaError.ERROR_REASON_INVALID_REQUEST).build())
                )
            TvPlayerActivity.openCast(
                app,
                episodeId,
                startMs = request.currentTime.coerceAtLeast(0),
                autoplay = request.autoplay ?: true,
            )
            mediaManager.setDataFromLoad(request)
            return Tasks.forResult(request)
        }
    }
}
