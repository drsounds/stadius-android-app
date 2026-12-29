package se.stadius.app.tv

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.support.v4.media.session.MediaSessionCompat
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import se.stadius.app.features.player.FastStart
import se.stadius.app.features.player.PlayBugOverlay
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.ext.mediasession.MediaSessionConnector
import com.google.android.exoplayer2.ui.StyledPlayerControlView
import com.google.android.exoplayer2.ui.StyledPlayerView
import com.google.android.exoplayer2.util.MimeTypes
import kotlinx.coroutines.launch
import se.stadius.app.R
import se.stadius.app.models.Enclosure
import se.stadius.app.models.Node
import se.stadius.app.service.StadiusServices
import se.stadius.app.tv.cast.TvCastReceiver

/**
 * Plays an episode or video on the TV with ExoPlayer's own controls, which are made for a remote:
 * the D-pad brings them up and moves between play/pause, rewind, fast-forward and the seek bar,
 * and the media keys (play/pause, rewind, fast-forward) work with or without them. A media
 * session hands the remote's and Google Assistant's transport commands to the player.
 *
 * The file is resolved exactly as on the phone (StadiusServices.show().getEnclosure(), so Mux HLS
 * for Spacify), and progress goes into the same watch history, so "Continue watching" resumes
 * where the phone or the TV left off.
 */
class TvPlayerActivity : ComponentActivity() {
    companion object {
        private const val EXTRA_EPISODE_ID = "episode_id"
        private const val EXTRA_START_MS = "start_ms"
        private const val EXTRA_AUTOPLAY = "autoplay"
        private const val HISTORY_TICK_MS = 10_000L

        fun open(context: Context, episodeId: String) {
            context.startActivity(Intent(context, TvPlayerActivity::class.java).putExtra(EXTRA_EPISODE_ID, episodeId))
        }

        /**
         * Plays what a phone cast to the TV (se.stadius.app.tv.cast.TvCastReceiver): from where the
         * phone was ([startMs]) instead of the watch history, playing or paused as it was.
         */
        fun openCast(context: Context, episodeId: String, startMs: Long, autoplay: Boolean) {
            context.startActivity(
                Intent(context, TvPlayerActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    .putExtra(EXTRA_EPISODE_ID, episodeId)
                    .putExtra(EXTRA_START_MS, startMs)
                    .putExtra(EXTRA_AUTOPLAY, autoplay)
            )
        }
    }

    private lateinit var playerView: StyledPlayerView
    private lateinit var titleView: TextView
    private var player: ExoPlayer? = null
    private var session: MediaSessionCompat? = null
    private var enclosure: Enclosure? = null
    private var resumeAtMs: Long = 0
    private var playWhenReady = true
    private val handler = Handler(Looper.getMainLooper())
    private val historyTick = object : Runnable {
        override fun run() {
            recordProgress(force = false)
            handler.postDelayed(this, HISTORY_TICK_MS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val episodeId = intent.getStringExtra(EXTRA_EPISODE_ID) ?: run {
            finish()
            return
        }
        playerView = StyledPlayerView(this).apply {
            setBackgroundColor(Color.BLACK)
            keepScreenOn = true
            useController = true
            controllerShowTimeoutMs = 5000
            setShowBuffering(StyledPlayerView.SHOW_BUFFERING_ALWAYS)
            setShowNextButton(false)
            setShowPreviousButton(false)
            setShowShuffleButton(false)
            setShowSubtitleButton(true)
        }
        titleView = TextView(this).apply {
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
            setShadowLayer(8f, 0f, 2f, Color.BLACK)
            // TV overscan: stay 48 x 27 dp clear of the edges.
            val h = (48 * resources.displayMetrics.density).toInt()
            val v = (27 * resources.displayMetrics.density).toInt()
            setPadding(h, v, h, v)
        }
        playerView.setControllerVisibilityListener(StyledPlayerControlView.VisibilityListener { visibility ->
            titleView.visibility = visibility
        })
        setContentView(FrameLayout(this).apply {
            addView(playerView, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
            addView(titleView, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP))
        })

        lifecycleScope.launch {
            val resolved = try {
                StadiusServices.show(this@TvPlayerActivity).getEnclosure(episodeId)
            } catch (e: Exception) {
                null
            }
            if (resolved == null || !resolved.url.startsWith("http")) {
                Toast.makeText(this@TvPlayerActivity, R.string.tv_not_playable, Toast.LENGTH_LONG).show()
                finish()
                return@launch
            }
            enclosure = resolved
            titleView.text = listOfNotNull(
                (resolved.consumable as? se.stadius.app.models.Episode)?.show?.name?.takeIf { it.isNotBlank() && it != resolved.name },
                resolved.name,
            ).joinToString(" · ")
            val castStartMs = intent.getLongExtra(EXTRA_START_MS, -1L)
            if (savedInstanceState == null && castStartMs >= 0) {
                resumeAtMs = castStartMs
                playWhenReady = intent.getBooleanExtra(EXTRA_AUTOPLAY, true)
            } else {
                resumeAtMs = resolved.consumable?.let { StadiusServices.library(this@TvPlayerActivity).getWatchHistory(it.uri)?.resumePosition } ?: 0
            }
            if (lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.STARTED)) startPlayer()
        }
    }

    override fun onStart() {
        super.onStart()
        if (enclosure != null && player == null) startPlayer()
    }

    override fun onStop() {
        releasePlayer()
        super.onStop()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun startPlayer() {
        val enclosure = enclosure ?: return
        val item = MediaItem.Builder()
            .setUri(enclosure.url)
            .apply { if (enclosure.contentType == "video/hls" || enclosure.url.contains(".m3u8")) setMimeType(MimeTypes.APPLICATION_M3U8) }
            .build()
        val exo = FastStart.configure(ExoPlayer.Builder(this), this).build().also { player = it }
        exo.setMediaSource(FastStart.mediaSource(this, item))
        if (resumeAtMs > 0) exo.seekTo(resumeAtMs)
        exo.playWhenReady = playWhenReady
        exo.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_ENDED) {
                    recordProgress(force = true)
                    finish()
                }
            }
        })
        exo.prepare()
        playerView.player = exo
        // The bug over the video's own picture, as on the phone and the web.
        PlayBugOverlay.attach(lifecycleScope, playerView, exo)
        session = MediaSessionCompat(this, "SpacePlayTv").also { s ->
            MediaSessionConnector(s).setPlayer(exo)
            s.isActive = true
            // Phones casting to the TV see and control this player through its media session.
            TvCastReceiver.setSession(s.sessionToken)
        }
        handler.postDelayed(historyTick, HISTORY_TICK_MS)
    }

    private fun releasePlayer() {
        handler.removeCallbacks(historyTick)
        val exo = player ?: return
        recordProgress(force = true)
        resumeAtMs = exo.currentPosition
        playWhenReady = exo.playWhenReady
        session?.run {
            TvCastReceiver.setSession(null)
            isActive = false
            release()
        }
        session = null
        playerView.player = null
        exo.release()
        player = null
    }

    private fun recordProgress(force: Boolean) {
        val exo = player ?: return
        val node: Node = enclosure?.consumable ?: return
        val duration = exo.duration
        if (exo.currentPosition <= 0 || duration <= 0) return
        StadiusServices.library(this).recordProgress(node, exo.currentPosition, duration, force, isVideo = true)
    }

    /** Hands the remote to the player view first: it shows the controls and handles media keys. */
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP && playerView.isControllerFullyVisible) {
            // First Back hides the controls, as TV players do; the next one leaves.
            playerView.hideController()
            return true
        }
        if (event.keyCode == KeyEvent.KEYCODE_BACK) return super.dispatchKeyEvent(event)
        return playerView.dispatchKeyEvent(event) || super.dispatchKeyEvent(event)
    }
}
