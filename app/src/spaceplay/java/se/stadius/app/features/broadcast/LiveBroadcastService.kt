package se.stadius.app.features.broadcast

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import android.view.SurfaceView
import com.pedro.common.ConnectChecker
import com.pedro.encoder.input.sources.audio.MicrophoneSource
import com.pedro.encoder.input.sources.video.Camera2Source
import com.pedro.library.generic.GenericStream
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import se.stadius.app.R
import se.stadius.app.service.spacify.LiveStatus
import se.stadius.app.service.spacify.SpacifyApiException
import se.stadius.app.service.spacify.SpacifyLive

/**
 * Space Play's livestream ("+" › "Start a livestream"): the camera and microphone
 * published to the episode's Mux live stream over RTMPS, from a foreground service
 * (types camera and microphone) so the broadcast goes on while the app is in the
 * background. [LiveBroadcastActivity] shows the camera and the controls; the
 * notification has Pause/Resume and End too.
 *
 * Going live, pausing and ending are told to Spacify (set_live_state) besides
 * starting and stopping the stream; Mux's own events (mux-webhook) say the same, so
 * viewers see the right state even if the app is killed. A pause stops sending: Mux
 * shows its slate and keeps one recording for up to 30 minutes.
 */
class LiveBroadcastService : Service(), ConnectChecker {
    enum class Phase { PREVIEW, CONNECTING, LIVE, PAUSED, ENDING, ENDED, FAILED }

    data class State(
        val episodeId: String,
        val title: String,
        val phase: Phase,
        /** When this broadcast first went live (ms), for the running time. */
        val liveSince: Long? = null,
        val viewersNow: Long? = null,
        val views: Long? = null,
        val muted: Boolean = false,
        /** Why it failed or reconnects, for the screen. */
        val message: String? = null,
        /** Portrait (720×1280) or landscape (1280×720). */
        val portrait: Boolean = true,
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var live: SpacifyLive
    private lateinit var notifications: NotificationManager
    private var stream: GenericStream? = null
    private var streamUrl: String? = null
    private var statsJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        live = SpacifyLive(applicationContext)
        notifications = getSystemService(NotificationManager::class.java)
        notifications.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, getString(R.string.livestream_channel), NotificationManager.IMPORTANCE_LOW)
        )
        instance = this
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PREPARE -> prepare(intent)
            ACTION_GO_LIVE -> goLive()
            ACTION_PAUSE -> pause()
            ACTION_END -> end()
            ACTION_DISCARD -> discard()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        statsJob?.cancel()
        stream?.release()
        stream = null
        releaseWakeLock()
        scope.cancel()
        if (instance === this) instance = null
        if (_state.value?.phase != Phase.ENDED) _state.value = null
        super.onDestroy()
    }

    private fun prepare(intent: Intent) {
        // Every startForegroundService() has to be answered with startForeground().
        if (!startForegroundSafely()) return
        val episodeId = intent.getStringExtra(EXTRA_EPISODE_ID) ?: return stopIfIdle()
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val portrait = intent.getBooleanExtra(EXTRA_PORTRAIT, true)
        val current = _state.value
        if (stream != null && current?.episodeId == episodeId) return
        if (stream != null && current != null && current.phase in listOf(Phase.LIVE, Phase.PAUSED, Phase.CONNECTING, Phase.ENDING)) {
            // Another broadcast is on: that one stays until it's ended.
            return
        }
        stream?.release()
        streamUrl = intent.getStringExtra(EXTRA_STREAM_URL)
        _state.value = State(episodeId, title, Phase.PREVIEW, portrait = portrait)
        update()
        val created = GenericStream(this, this, Camera2Source(this), MicrophoneSource()).apply {
            getGlInterface().autoHandleOrientation = true
            getStreamClient().setReTries(RETRIES)
        }
        val prepared = try {
            created.prepareVideo(VIDEO_WIDTH, VIDEO_HEIGHT, VIDEO_BITRATE, fps = 30, rotation = if (portrait) 90 else 0) &&
                created.prepareAudio(AUDIO_SAMPLE_RATE, true, AUDIO_BITRATE)
        } catch (e: IllegalArgumentException) {
            false
        }
        if (!prepared) {
            created.release()
            fail(getString(R.string.livestream_camera_failed))
            return
        }
        stream = created
    }

    private fun startForegroundSafely(): Boolean = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            startForeground(
                NOTIFICATION_ID,
                notification(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA or ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification())
        }
        true
    } catch (e: RuntimeException) {
        // Without the camera or microphone grant (or from the background) it can't start.
        Log.w(TAG, "Can't broadcast", e)
        if (stream == null) {
            _state.value = null
            stopSelf()
        }
        false
    }

    private fun stopIfIdle() {
        if (stream == null) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    /** Shows the camera in [surfaceView] (the broadcast goes on without it). */
    fun attachPreview(surfaceView: SurfaceView) {
        val s = stream ?: return
        if (s.isOnPreview) s.stopPreview()
        try {
            s.startPreview(surfaceView)
        } catch (e: RuntimeException) {
            Log.w(TAG, "No preview", e)
        }
    }

    fun detachPreview() {
        stream?.takeIf { it.isOnPreview }?.stopPreview()
    }

    fun switchCamera() {
        (stream?.videoSource as? Camera2Source)?.switchCamera()
    }

    fun toggleMute() {
        val mic = stream?.audioSource as? MicrophoneSource ?: return
        if (mic.isMuted()) mic.unMute() else mic.mute()
        _state.update { it?.copy(muted = mic.isMuted()) }
    }

    private fun goLive() {
        val s = stream ?: return
        val current = _state.value ?: return
        if (s.isStreaming || current.phase == Phase.ENDING || current.phase == Phase.ENDED) return
        _state.value = current.copy(phase = Phase.CONNECTING, message = null)
        update()
        scope.launch {
            try {
                // A scheduled episode started later reads its stream key now.
                val url = streamUrl ?: live.ingest(current.episodeId).streamUrl.also { streamUrl = it }
                if (!s.isStreaming) s.startStream(url)
                acquireWakeLock()
            } catch (e: Exception) {
                fail(errorText(e))
            }
        }
    }

    private fun pause() {
        val s = stream ?: return
        if (_state.value?.phase !in listOf(Phase.LIVE, Phase.CONNECTING, Phase.FAILED)) return
        if (s.isStreaming) s.stopStream()
        releaseWakeLock()
        statsJob?.cancel()
        _state.update { it?.copy(phase = Phase.PAUSED, message = null) }
        update()
        tell(LiveStatus.PAUSED)
    }

    private fun end() {
        val current = _state.value ?: return stopSelf()
        if (current.phase == Phase.ENDING || current.phase == Phase.ENDED) return
        stream?.let { if (it.isStreaming) it.stopStream() }
        releaseWakeLock()
        statsJob?.cancel()
        _state.value = current.copy(phase = Phase.ENDING, message = null)
        update()
        scope.launch {
            val ended = try {
                withContext(Dispatchers.IO) { live.setState(current.episodeId, LiveStatus.ENDED) }
                true
            } catch (e: Exception) {
                Log.w(TAG, "Couldn't end the broadcast on Spacify", e)
                false
            }
            stream?.release()
            stream = null
            _state.update {
                it?.copy(phase = Phase.ENDED, message = if (ended) null else getString(R.string.livestream_end_failed))
            }
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    /** Closed before going live: the episode stays ready to go live later. */
    private fun discard() {
        val phase = _state.value?.phase
        if (phase == Phase.LIVE || phase == Phase.PAUSED || phase == Phase.CONNECTING) return
        _state.value = null
        stream?.release()
        stream = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun fail(message: String) {
        _state.update { it?.copy(phase = Phase.FAILED, message = message) }
        releaseWakeLock()
        update()
    }

    /** Tells Spacify (set_live_state); the broadcast goes on whatever it answers. */
    private fun tell(status: LiveStatus) {
        val id = _state.value?.episodeId ?: return
        scope.launch {
            try {
                withContext(Dispatchers.IO) { live.setState(id, status) }
            } catch (e: Exception) {
                Log.w(TAG, "set_live_state $status failed", e)
            }
        }
    }

    private fun pollStats() {
        statsJob?.cancel()
        statsJob = scope.launch {
            while (isActive) {
                val id = _state.value?.episodeId ?: break
                try {
                    val stats = withContext(Dispatchers.IO) { live.stats(id) }
                    _state.update { it?.copy(viewersNow = stats.viewersNow ?: it.viewersNow, views = stats.views ?: it.views) }
                    update()
                } catch (e: Exception) {
                    // Numbers are a nicety: try again later.
                }
                delay(STATS_INTERVAL_MS)
            }
        }
    }

    private fun errorText(e: Exception): String = when ((e as? SpacifyApiException)?.status) {
        401 -> getString(R.string.upload_video_signed_out)
        403 -> getString(R.string.upload_video_needs_permission)
        409 -> getString(R.string.livestream_already_ended)
        else -> getString(R.string.livestream_connection_failed)
    }

    // ---- ConnectChecker (called on the stream's own threads) -----------------------------

    override fun onConnectionStarted(url: String) {}

    override fun onConnectionSuccess() {
        scope.launch {
            _state.update { it?.copy(phase = Phase.LIVE, liveSince = it.liveSince ?: System.currentTimeMillis(), message = null) }
            update()
            tell(LiveStatus.LIVE)
            pollStats()
        }
    }

    override fun onConnectionFailed(reason: String) {
        scope.launch {
            val s = stream ?: return@launch
            if (s.getStreamClient().reTry(RETRY_DELAY_MS, reason)) {
                _state.update { it?.copy(phase = Phase.CONNECTING, message = getString(R.string.livestream_reconnecting)) }
                update()
            } else {
                if (s.isStreaming) s.stopStream()
                statsJob?.cancel()
                fail(getString(R.string.livestream_connection_failed))
            }
        }
    }

    override fun onDisconnect() {}

    override fun onAuthError() {
        scope.launch {
            stream?.let { if (it.isStreaming) it.stopStream() }
            fail(getString(R.string.livestream_connection_failed))
        }
    }

    override fun onAuthSuccess() {}

    // ---- Notification and wake lock -------------------------------------------------------

    private fun update() {
        if (_state.value != null && _state.value?.phase != Phase.ENDED) notifications.notify(NOTIFICATION_ID, notification())
    }

    private fun notification(): Notification {
        val current = _state.value
        val open = PendingIntent.getActivity(
            this, 0,
            Intent(this, LiveBroadcastActivity::class.java)
                .putExtra(EXTRA_EPISODE_ID, current?.episodeId)
                .putExtra(EXTRA_TITLE, current?.title)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        fun action(label: Int, action: String, code: Int) = Notification.Action.Builder(
            null, getString(label),
            PendingIntent.getService(this, code, Intent(this, LiveBroadcastService::class.java).setAction(action), PendingIntent.FLAG_IMMUTABLE)
        ).build()
        val text = when (current?.phase) {
            Phase.LIVE -> current.viewersNow?.let { resources.getQuantityString(R.plurals.livestream_viewers, it.toInt(), it.toInt()) }
                ?: getString(R.string.livestream_live)
            Phase.PAUSED -> getString(R.string.livestream_paused)
            Phase.CONNECTING -> current.message ?: getString(R.string.livestream_connecting)
            Phase.FAILED -> current.message
            Phase.ENDING -> getString(R.string.livestream_ending)
            else -> getString(R.string.livestream_ready)
        }
        val builder = Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_status)
            .setContentTitle(current?.title ?: getString(R.string.start_livestream))
            .setContentText(text)
            .setContentIntent(open)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(Notification.CATEGORY_SERVICE)
        when (current?.phase) {
            Phase.LIVE, Phase.CONNECTING -> {
                builder.addAction(action(R.string.livestream_pause, ACTION_PAUSE, 1))
                builder.addAction(action(R.string.livestream_end, ACTION_END, 2))
            }
            Phase.PAUSED, Phase.FAILED -> {
                builder.addAction(action(R.string.livestream_resume, ACTION_GO_LIVE, 3))
                builder.addAction(action(R.string.livestream_end, ACTION_END, 2))
            }
            else -> {}
        }
        return builder.build()
    }

    private fun acquireWakeLock() {
        if (wakeLock?.isHeld == true) return
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "SpacePlay:livestream")
            .apply { acquire(MAX_WAKE_MS) }
    }

    private fun releaseWakeLock() {
        wakeLock?.takeIf { it.isHeld }?.release()
        wakeLock = null
    }

    companion object {
        private const val TAG = "LiveBroadcastService"
        private const val CHANNEL_ID = "livestreams"
        private const val NOTIFICATION_ID = 7501
        private const val VIDEO_WIDTH = 1280
        private const val VIDEO_HEIGHT = 720
        private const val VIDEO_BITRATE = 2_500_000
        private const val AUDIO_SAMPLE_RATE = 44100
        private const val AUDIO_BITRATE = 128_000
        private const val RETRIES = 10
        private const val RETRY_DELAY_MS = 5000L
        private const val STATS_INTERVAL_MS = 30_000L
        private const val MAX_WAKE_MS = 13 * 60 * 60 * 1000L

        const val EXTRA_EPISODE_ID = "episode_id"
        const val EXTRA_TITLE = "title"
        const val EXTRA_STREAM_URL = "stream_url"
        const val EXTRA_PORTRAIT = "portrait"
        private const val ACTION_PREPARE = "se.stadius.app.action.LIVE_PREPARE"
        private const val ACTION_GO_LIVE = "se.stadius.app.action.LIVE_GO"
        private const val ACTION_PAUSE = "se.stadius.app.action.LIVE_PAUSE"
        private const val ACTION_END = "se.stadius.app.action.LIVE_END"
        private const val ACTION_DISCARD = "se.stadius.app.action.LIVE_DISCARD"

        private val _state = MutableStateFlow<State?>(null)

        /** The broadcast's state, for the screen; null when none is set up. */
        val state: StateFlow<State?> = _state.asStateFlow()

        /** The running service (same process), for the camera preview and its buttons. */
        @Volatile
        internal var instance: LiveBroadcastService? = null
            private set

        /** Sets up the camera for [episodeId]. Call it while the app is in the foreground with the permissions granted. */
        fun prepare(context: Context, episodeId: String, title: String, streamUrl: String?, portrait: Boolean) {
            context.startForegroundService(
                Intent(context, LiveBroadcastService::class.java)
                    .setAction(ACTION_PREPARE)
                    .putExtra(EXTRA_EPISODE_ID, episodeId)
                    .putExtra(EXTRA_TITLE, title)
                    .putExtra(EXTRA_STREAM_URL, streamUrl)
                    .putExtra(EXTRA_PORTRAIT, portrait)
            )
        }

        fun goLive(context: Context) = send(context, ACTION_GO_LIVE)
        fun pause(context: Context) = send(context, ACTION_PAUSE)
        fun end(context: Context) = send(context, ACTION_END)
        fun discard(context: Context) = send(context, ACTION_DISCARD)

        /** Forgets a finished broadcast's state (after its screen has shown it). */
        fun clearEnded() {
            if (_state.value?.phase == Phase.ENDED) _state.value = null
        }

        private fun send(context: Context, action: String) {
            if (instance == null) return
            context.startService(Intent(context, LiveBroadcastService::class.java).setAction(action))
        }
    }
}
