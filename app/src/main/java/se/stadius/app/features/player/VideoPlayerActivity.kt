package se.stadius.app.features.player

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.app.PictureInPictureParams
import android.app.RemoteAction
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Rect
import android.graphics.drawable.Icon
import android.util.Rational
import android.widget.PopupMenu
import android.graphics.BlendMode
import android.graphics.BlendModeColorFilter
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.drawable.LayerDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import com.squareup.picasso.Picasso
import android.widget.ImageView
import android.view.ViewGroup
import android.view.animation.Animation
import android.widget.*
import androidx.annotation.NonNull
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.preference.PreferenceManager
import com.google.android.exoplayer2.C
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.metadata.Metadata
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.hls.HlsMediaSource
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector
import com.google.android.exoplayer2.util.MimeTypes
import com.google.android.exoplayer2.video.VideoSize
import com.google.android.exoplayer2.ui.PlayerView
import com.google.android.exoplayer2.upstream.DataSource
import com.google.android.exoplayer2.upstream.DefaultBandwidthMeter
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory
import com.google.android.exoplayer2.util.Util
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.MainActivity
import se.stadius.app.R
import se.stadius.app.models.Episode
import se.stadius.app.cast.Cast
import se.stadius.app.cast.CastMedia
import se.stadius.app.cast.CastPlayerBinding
import se.stadius.app.cast.CastPlayerHost
import se.stadius.app.models.PlayableCreativeNode
import se.stadius.app.deeplink.DeepLink
import se.stadius.app.deeplink.DeepLinks
import se.stadius.app.deeplink.ServiceProviders
import se.stadius.app.deeplink.SpacifyServiceProvider
import se.stadius.app.models.Enclosure
import se.stadius.app.service.StadiusServices
import se.stadius.app.ui.component.HTML5PlayerView
import se.stadius.app.utils.formatDuration
import java.util.*
import kotlin.time.ExperimentalTime


fun View.applyEdgeToEdgeInsetsAtTop() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, windowInsets ->
        val typeMask = WindowInsetsCompat.Type.statusBars() or
                    WindowInsetsCompat.Type.navigationBars() or
                    WindowInsetsCompat.Type.ime()
        val insets = windowInsets.getInsets(typeMask)
        view.updateLayoutParams<ViewGroup.MarginLayoutParams> {
            topMargin = insets.top
        }
        WindowInsetsCompat.CONSUMED
    }
}


class VideoPlayerActivity : AppCompatActivity() {
    companion object {
        // "Slow zoom" per the ask: noticeably longer than a typical UI
        // transition (~150-200ms) so the scale change reads as deliberate.
        private const val CONTROLS_TRANSITION_DURATION_MS = 320L
        private const val CONTROLS_HIDDEN_SCALE = 0.85f
        private const val STATE_PLAYBACK_POSITION_SECONDS = "playback_position_seconds"
        private const val POSITION_TICK_MS = 500L
        private const val SEEK_STEP_MS = 15_000L
        // Picture in picture: the window's buttons send these back to the activity.
        private const val ACTION_PIP_CONTROL = "se.stadius.app.player.PIP_CONTROL"
        private const val EXTRA_PIP_CONTROL = "control"
        private const val PIP_PREVIOUS = 1
        private const val PIP_PLAY = 2
        private const val PIP_PAUSE = 3
        private const val PIP_NEXT = 4
        private val PLAYBACK_SPEEDS = listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f)
        // Android refuses aspect ratios outside 1:2.39..2.39:1 for the PiP window.
        private val PIP_MIN_ASPECT = Rational(100, 239)
        private val PIP_MAX_ASPECT = Rational(239, 100)
        // Below this height (a phone on its side) the buttons and icons under the
        // seek bar share one row, so they stay clear of the play button.
        private const val SHORT_SCREEN_HEIGHT_DP = 480
    }

    /** Which player the current layout holds. */
    private enum class PlayerKind { YOUTUBE, M3U8, HTML5 }
    private var playerKind: PlayerKind? = null
    // The YouTube video to load once the YouTube player is ready.
    private var youTubeUri: Uri? = null
    private var prevTrackButton: ImageButton? = null
    private var nextTrackButton: ImageButton? = null
    private var speedButton: ImageButton? = null
    private var subtitlesButton: ImageButton? = null
    private var qualityButton: ImageButton? = null
    private var pipButton: ImageButton? = null
    private var moreEpisodesButton: Button? = null
    private var discoverMoreButton: Button? = null
    private var trackSelector: DefaultTrackSelector? = null
    // Kept across episodes in the queue.
    private var playbackSpeed: Float = 1f
    // The subtitle language picked (null: off).
    private var subtitleLanguage: String? = null
    // The highest video quality picked (null: automatic).
    private var maxVideoHeight: Int? = null
    // Whether the HLS stream has a picture (audio-only streams never go to picture in picture).
    private var hasVideoFrame: Boolean = false
    private var videoAspectRatio: Rational? = null
    private val pipSupported: Boolean by lazy {
        packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
    }
    private var savedRootPadding: Rect? = null
    private val pipReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.getIntExtra(EXTRA_PIP_CONTROL, 0)) {
                PIP_PREVIOUS -> model.previousInQueue?.let { playQueueItem(it) }
                PIP_PLAY -> exoPlayButton?.performClick()
                PIP_PAUSE -> exoPauseButton?.performClick()
                PIP_NEXT -> model.nextInQueue?.let { playQueueItem(it) }
            }
        }
    }
    private var backButton: ImageButton? = null
    private var player: SimpleExoPlayer? = null
    private var playerView: PlayerView? = null
    private var mediaSource: MediaSource? = null
    private var model: VideoPlayerViewModel = VideoPlayerViewModel()
    private var youTubePlayerView: YouTubePlayerView? = null
    private var html5PlayerView: HTML5PlayerView? = null
    private var playerControlsLayout: RelativeLayout? = null
    private var topControlsLayout: View? = null
    private var bottomControlsLayout: View? = null
    private var transportControlsLayout: View? = null
    private var descriptionTextView: TextView? = null
    // Restored from onSaveInstanceState so a process death/recreate (or the
    // very first load) resumes the YouTube video where the user left off
    // instead of always starting over at 0. Only meaningful for the very
    // first initializeYouTubePlayer() call on this activity instance - see
    // the onStart() guard below for why that's the only time it runs.
    private var restoredPositionSeconds: Float = 0f
    private var playerControlsVisibilityTimer: Timer? = null
    private var exoRewindButton: ImageButton? = null
    private var exoForwardButton: ImageButton? = null
    private var exoPlayButton: ImageButton? = null
    private var exoPauseButton: ImageButton? = null
    // True while the player's loading spinner is on screen (ExoPlayer
    // buffering while it's meant to play, or YouTube's BUFFERING state).
    // The play/pause button is hidden then, so it doesn't sit on top of
    // the spinner.
    private var isBuffering: Boolean = false
    private var youTubePlayer: YouTubePlayer? = null
    private var youTubePlayerSeekBar: SeekBar? = null
    private var isOverlayTimerActive: Boolean = false
    private var isSeeking: Boolean = false
    private var positionTextView: TextView? = null
    private var durationTextView: TextView? = null
    private var titleTextView: TextView? = null
    private var subTitleTextView: TextView? = null
    private var shareButton: ImageButton? = null
    private var videoGlass: RelativeLayout? = null
    private var view: View? = null
    private var accentColorHtml: String = "#ffffff"
    private val positionHandler = Handler(Looper.getMainLooper())
    // The HLS stream the m3u8 player plays, kept so the player can be rebuilt
    // when the activity comes back after onStop() released it.
    private var m3u8Uri: Uri? = null
    // Where the m3u8 player was, and whether it was meant to play, when
    // onStop() released it.
    private var m3u8ResumePositionMs: Long = 0
    private var m3u8ResumePlaying: Boolean = true
    // Whether the m3u8 player was meant to play when the user started
    // dragging the seek bar, so letting go doesn't start a paused video.
    private var playingBeforeSeek: Boolean = false
    // Casting the m3u8 stream to a Chromecast (Space Play only; null elsewhere). While it casts
    // there is no local player: the controls drive the TV (see castHost).
    private var castBinding: CastPlayerBinding? = null
    private var castStatusTextView: TextView? = null
    private val isCasting: Boolean get() = castBinding?.isCasting == true

    var band_width_meter = DefaultBandwidthMeter()
    @OptIn(ExperimentalTime::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        restoredPositionSeconds = savedInstanceState?.getFloat(STATE_PLAYBACK_POSITION_SECONDS) ?: 0f
        setContentView(R.layout.activity_video_player_loading)

        // Add this block:
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)
        this.accentColorHtml = sharedPreferences.getString("accent_color", "#ffffff")!!
        if (supportActionBar != null) {
            supportActionBar!!.hide()
        }
        model.enclosure.observe(this, Observer<Enclosure?> { content ->
            if (content != null) {
                title = content.name
                model.updateQueue(content)
                initializePlayer(Uri.parse(content.url))
            }
        })
        model.playbackState.observe(this, Observer<PlaybackState?> { playbackState ->
            if (playbackState != null) {
                updatePlayPauseButtons(playbackState == PlaybackState.PLAYING)
                updatePipParams()
            }
        })
        model.queueIndex.observe(this, Observer<Int?> { updateQueueButtons() })
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(pipReceiver, IntentFilter(ACTION_PIP_CONTROL), RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(pipReceiver, IntentFilter(ACTION_PIP_CONTROL))
        }
        model.position.observe(this, Observer<Float?> { pos ->
            if (pos != null) {
               if (youTubePlayerSeekBar != null) {
                   if (!isSeeking) {
                       youTubePlayerSeekBar!!.progress = pos.toInt()
                   }
               }
                positionTextView?.text = formatDuration((pos * 1000).toLong())
            }
        })
        model.duration.observe(this, Observer<Float?> { dur ->
            if (dur != null) {
                if (youTubePlayerSeekBar != null) {
                    if (!isSeeking) {
                        youTubePlayerSeekBar!!.max = dur.toInt()
                    }
                }
                durationTextView?.text = formatDuration((dur * 1000).toLong())
            }
        })
    }
    private fun initializePlayer(uri: Uri) {
        val kind = when {
            uri.toString().startsWith("https://youtu.be/") ||
                uri.toString().startsWith("https://www.youtube.com/watch") -> PlayerKind.YOUTUBE
            uri.toString().endsWith(".html") -> PlayerKind.HTML5
            else -> PlayerKind.M3U8
        }
        // The next episode in the queue: keep the player and give it the new video.
        if (kind == playerKind && kind != PlayerKind.HTML5) {
            switchMedia(kind, uri)
            return
        }
        releaseForNewLayout()
        playerKind = kind
        when (kind) {
            PlayerKind.YOUTUBE -> initializeYouTubePlayer(uri)
            PlayerKind.HTML5 -> initializeHTML5Player(uri)
            PlayerKind.M3U8 -> initializeM3u8Player(uri)
        }
        bindExtraControls()
    }

    /** Lets go of the current player before another kind of player's layout replaces it. */
    private fun releaseForNewLayout() {
        castBinding?.release()
        castBinding = null
        releasePlayer()
        m3u8Uri = null
        youTubePlayerView?.let {
            lifecycle.removeObserver(it)
            it.release()
        }
        youTubePlayerView = null
        youTubePlayer = null
        hasVideoFrame = false
        videoAspectRatio = null
        isBuffering = false
    }

    /** Plays [uri] in the player that's already on screen (an episode picked from the queue). */
    private fun switchMedia(kind: PlayerKind, uri: Uri) {
        updateTitleText()
        updateDescriptionText()
        model.position.value = 0f
        model.duration.value = 0f
        when (kind) {
            PlayerKind.YOUTUBE -> {
                youTubeUri = uri
                val player = youTubePlayer ?: return // onReady() loads youTubeUri.
                val videoId = youTubeVideoId(uri) ?: return
                lifecycleScope.launch {
                    player.loadVideo(videoId, historyResumePositionMs() / 1000f)
                }
            }
            PlayerKind.M3U8 -> {
                // A Cast session picks the new episode up when the player binds again.
                castBinding?.release()
                castBinding = null
                releasePlayer()
                hasVideoFrame = false
                videoAspectRatio = null
                hideArtwork()
                showArtwork()
                m3u8Uri = uri
                lifecycleScope.launch {
                    val startMs = historyResumePositionMs()
                    if (player == null && m3u8Uri == uri) startM3u8(uri, startMs)
                }
            }
            PlayerKind.HTML5 -> Unit
        }
        updatePipParams()
    }

    private fun youTubeVideoId(uri: Uri): String? =
        uri.getQueryParameter("v") ?: uri.pathSegments.lastOrNull()

    /**
     * Plays [episode] from the queue in this player: its enclosure is looked
     * up like the first one was, and the enclosure observer hands it over.
     */
    private fun playQueueItem(episode: Episode) {
        val enclosure = episode.enclosure ?: episode.enclosures.firstOrNull() ?: return
        flushWatchHistory()
        restoredPositionSeconds = 0f
        // A recreated activity opens the episode playing now.
        intent?.data = Uri.parse("skyloft:enclosure:" + enclosure.slug)
        model.queueIndex.value = PlayQueue.indexOf(model.queue.value.orEmpty(), episode)
        model.loadEnclosureById(enclosure.slug, this)
    }
    public override fun onStart() {
        super.onStart()
        if (Util.SDK_INT > 23) {
            // Only load (and therefore only initialize the player) once per
            // activity instance. onStart() also fires every time the user
            // returns to this activity after backgrounding it - reloading
            // and reinitializing unconditionally reset the YouTube player
            // (and its playback position) back to the start on every such
            // "fast app switch", even though the still-alive player didn't
            // need to be touched at all.
            if (model.enclosure.value == null) {
                val uri = intent?.data
                if (uri != null) {
                    model.loadEnclosureByUri(uri, this)
                }
            }
            if (player == null && !isCasting) {
                m3u8Uri?.let { createM3u8Player(it, m3u8ResumePositionMs, m3u8ResumePlaying) }
            }
            if (playerView != null) {
                playerView!!.onResume()
            }
        }
    }

    public override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putFloat(STATE_PLAYBACK_POSITION_SECONDS, model.position.value ?: 0f)
    }

    public override fun onResume() {
        super.onResume()
        // The top/bottom control rows are positioned from a system bar inset
        // callback that fires once the window first delivers insets - if
        // that happens to land before the window/view is fully ready (e.g.
        // still mid-transition from the loading screen's setContentView()
        // swap), the rows can end up unpadded and out of bounds until
        // something else forces a fresh layout. Re-requesting insets on
        // every resume (including the very first one) self-heals that
        // instead of relying on the user backgrounding and returning to
        // trigger a relayout by accident.
        playerControlsLayout?.let { ViewCompat.requestApplyInsets(it) }
        if (Util.SDK_INT <= 23 || player == null) {
            if (Util.SDK_INT <= 23 && player == null && !isCasting) {
                m3u8Uri?.let { createM3u8Player(it, m3u8ResumePositionMs, m3u8ResumePlaying) }
            }
            if (playerView != null) {
                playerView!!.onResume()
            }
        }
    }

    public override fun onPause() {
        super.onPause()
        if (Util.SDK_INT <= 23) {
            if (playerView != null) {
                playerView!!.onPause()
            }
            releasePlayer()
        }
    }

    // The app targets API 36, where edge-to-edge is enforced and content draws
    // under the status/navigation bars by default. playerControlsLayout is a
    // full-bleed overlay (back/title/share row at the top, seek bar and
    // position row at the bottom), so without this its rows render underneath
    // the system bars instead of clear of them. Video playback is usually
    // watched in landscape, and with 3-button navigation a landscape nav bar
    // commonly sits on the *side* of the screen rather than the bottom - pad
    // all four sides, not just top/bottom, or the side-edge buttons (back,
    // share, rewind/forward) end up under it and become untappable.
    private fun applySystemBarInsetsPadding(view: View) {
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        ViewCompat.requestApplyInsets(view)
    }

    // seekbar_progress.xml is a two-layer drawable (grey background/remaining
    // track, white progress track) - tint only the progress layer with the
    // accent color instead of progressDrawable.setTint(), which would tint
    // both layers uniformly and defeat the point of having a separate
    // (deliberately plain dark grey) remaining-track color.
    private fun tintSeekBarProgress(seekBar: SeekBar, colorHex: String) {
        val drawable = seekBar.progressDrawable
        if (drawable is LayerDrawable) {
            drawable.findDrawableByLayerId(android.R.id.progress)?.setTint(Color.parseColor(colorHex))
        }
    }

    private fun releasePlayer() {
        stopPositionTicker()
        if (player != null) {
            m3u8ResumePositionMs = player!!.currentPosition
            m3u8ResumePlaying = player!!.playWhenReady &&
                player!!.playbackState != Player.STATE_ENDED
            player!!.release()
            player = null
            mediaSource = null
        }
        // No player, no spinner (casting, or a new item on the way).
        isBuffering = false
    }

    public override fun onStop() {
        super.onStop()
        flushWatchHistory()
        if (Util.SDK_INT > 23) {
            if (playerView != null) {
                playerView!!.onPause()
            }
            releasePlayer()
        }
    }

    public override fun onDestroy() {
        castBinding?.release()
        castBinding = null
        try {
            unregisterReceiver(pipReceiver)
        } catch (_: IllegalArgumentException) {
        }
        super.onDestroy()
    }
    // Saves how far the user got into the episode behind the current
    // enclosure to the watch history. Positions/durations are milliseconds.
    private fun recordWatchHistory(positionMs: Long, durationMs: Long, force: Boolean = false) {
        val consumable = model.enclosure.value?.consumable ?: return
        StadiusServices.library(this).recordProgress(consumable, positionMs, durationMs, force, isVideo = true)
    }

    // Writes the exact latest position (bypassing the history's write
    // throttling) - called when leaving the player, so nothing is lost.
    private fun flushWatchHistory() {
        val exoPlayer = player
        if (exoPlayer != null) {
            if (exoPlayer.currentPosition > 0) {
                recordWatchHistory(exoPlayer.currentPosition, exoPlayer.duration, force = true)
            }
        } else if (youTubePlayer != null || isCasting) {
            val positionSeconds = model.position.value ?: 0f
            val durationSeconds = model.duration.value ?: 0f
            if (positionSeconds > 0f) {
                recordWatchHistory((positionSeconds * 1000).toLong(), (durationSeconds * 1000).toLong(), force = true)
            }
        }
    }

    // Where to resume the current enclosure's episode from, in milliseconds,
    // according to the watch history (0 if never watched or finished).
    private suspend fun historyResumePositionMs(): Long {
        val consumable = model.enclosure.value?.consumable ?: return 0
        return StadiusServices.library(this).getWatchHistory(consumable.uri)?.resumePosition ?: 0
    }

    fun togglePlayerOverlay() {
        if (isInPictureInPictureMode) return
        if (playerControlsLayout!!.visibility == View.VISIBLE) {
            hidePlayerOverlay()
        } else {
            showPlayerOverlay()
        }
    }

    @OptIn(DelicateCoroutinesApi::class)
    private fun showPlayerOverlay() {
        val controls = playerControlsLayout ?: return
        controls.animate().cancel()
        topControlsLayout?.animate()?.cancel()
        bottomControlsLayout?.animate()?.cancel()
        transportControlsLayout?.animate()?.cancel()

        controls.visibility = View.VISIBLE
        topControlsLayout?.let {
            it.translationY = -it.height.toFloat()
            it.scaleX = CONTROLS_HIDDEN_SCALE
            it.scaleY = CONTROLS_HIDDEN_SCALE
        }
        bottomControlsLayout?.let {
            it.translationY = it.height.toFloat()
            it.scaleX = CONTROLS_HIDDEN_SCALE
            it.scaleY = CONTROLS_HIDDEN_SCALE
        }
        transportControlsLayout?.let {
            it.scaleX = CONTROLS_HIDDEN_SCALE
            it.scaleY = CONTROLS_HIDDEN_SCALE
        }

        controls.animate().alpha(1.0f).setDuration(CONTROLS_TRANSITION_DURATION_MS).setListener(null).start()
        topControlsLayout?.animate()?.translationY(0f)?.scaleX(1f)?.scaleY(1f)
            ?.setDuration(CONTROLS_TRANSITION_DURATION_MS)?.start()
        bottomControlsLayout?.animate()?.translationY(0f)?.scaleX(1f)?.scaleY(1f)
            ?.setDuration(CONTROLS_TRANSITION_DURATION_MS)?.start()
        transportControlsLayout?.animate()?.scaleX(1f)?.scaleY(1f)
            ?.setDuration(CONTROLS_TRANSITION_DURATION_MS)?.start()

        if (playerControlsVisibilityTimer != null && isOverlayTimerActive) {
            playerControlsVisibilityTimer!!.cancel()
            isOverlayTimerActive = false
        }
        playerControlsVisibilityTimer = Timer()
        playerControlsVisibilityTimer!!.schedule( object : TimerTask() {
            override fun run() {
                GlobalScope.launch(Dispatchers.Main) {
                    hidePlayerOverlay()
                    isOverlayTimerActive = false
                }
            }
        }, 5000)
        isOverlayTimerActive = true
    }

    private fun hidePlayerOverlay() {
        val controls = playerControlsLayout ?: return
        controls.animate().cancel()
        topControlsLayout?.animate()?.cancel()
        bottomControlsLayout?.animate()?.cancel()
        transportControlsLayout?.animate()?.cancel()

        controls.animate().alpha(0.0f).setDuration(CONTROLS_TRANSITION_DURATION_MS).setListener(object: AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                super.onAnimationEnd(animation)
                controls.visibility = View.GONE
            }
        }).start()
        topControlsLayout?.let {
            it.animate().translationY(-it.height.toFloat()).scaleX(CONTROLS_HIDDEN_SCALE).scaleY(CONTROLS_HIDDEN_SCALE)
                .setDuration(CONTROLS_TRANSITION_DURATION_MS).start()
        }
        bottomControlsLayout?.let {
            it.animate().translationY(it.height.toFloat()).scaleX(CONTROLS_HIDDEN_SCALE).scaleY(CONTROLS_HIDDEN_SCALE)
                .setDuration(CONTROLS_TRANSITION_DURATION_MS).start()
        }
        transportControlsLayout?.let {
            it.animate().scaleX(CONTROLS_HIDDEN_SCALE).scaleY(CONTROLS_HIDDEN_SCALE)
                .setDuration(CONTROLS_TRANSITION_DURATION_MS).start()
        }

        if (playerControlsVisibilityTimer != null && isOverlayTimerActive) {
            playerControlsVisibilityTimer!!.cancel()
            isOverlayTimerActive = false
        }
    }

    // Show on the first line, episode on the second - the same for every
    // player. Without a show the episode's name is the title on its own.
    private fun updateTitleText() {
        val enclosure = model.enclosure.value
        val episodeName = enclosure?.consumable?.name?.takeIf { it.isNotBlank() }
            ?: enclosure?.name?.takeIf { it.isNotBlank() }
        val showName = enclosure?.consumable?.belongsTo?.name?.takeIf { it.isNotBlank() }
        titleTextView?.text = showName ?: episodeName ?: ""
        subTitleTextView?.text = if (showName != null) episodeName ?: "" else ""
        subTitleTextView?.visibility = if (showName != null && episodeName != null) View.VISIBLE else View.GONE
    }

    // Shares the playing item: its own web address when the source has one,
    // else the app's deep link for the episode on the default content
    // provider (YouTube for Stadius, Spacify for Space Play).
    private fun shareCurrentItem() {
        val consumable = model.enclosure.value?.consumable ?: return
        val url = consumable.url?.takeIf { SpacifyServiceProvider.isPlayUrl(it) }
            ?: consumable.externalUrl?.takeIf { it.startsWith("http") }
            ?: consumable.slug?.takeIf { it.isNotBlank() }?.let {
                DeepLink(ServiceProviders.default.id, DeepLinks.TYPE_EPISODE, it).shareUrl
            }
            ?: consumable.url
        val share = Intent(Intent.ACTION_SEND)
        share.type = "text/plain"
        share.addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT)
        share.putExtra(Intent.EXTRA_SUBJECT, consumable.name)
        share.putExtra(Intent.EXTRA_TEXT, url)
        startActivity(Intent.createChooser(share, "Share link!"))
    }

    // The description sits below the top bar and is shown/hidden together
    // with it: prefer the video's own description (e.g. a YouTube video's
    // snippet.description, when a data source ever populates it) and fall
    // back to the episode's description; hide it entirely if neither is set.
    private fun updateDescriptionText() {
        val enclosure = model.enclosure.value
        val description = enclosure?.description?.takeIf { it.isNotBlank() }
            ?: enclosure?.consumable?.description?.takeIf { it.isNotBlank() }
        descriptionTextView?.text = description
        descriptionTextView?.visibility = if (description != null) View.VISIBLE else View.GONE
    }
    @SuppressLint("ClickableViewAccessibility")
    private fun initializeYouTubePlayer(uri: Uri) {
        youTubeUri = uri
        // YouTube videos are 16:9; the picture in picture window follows that.
        videoAspectRatio = Rational(16, 9)
        setContentView(R.layout.activity_video_player_youtube)
        playerControlsLayout = findViewById(R.id.playerControlsLayout)
        applySystemBarInsetsPadding(playerControlsLayout!!)
        topControlsLayout = findViewById(R.id.topControlsLayout)
        bottomControlsLayout = findViewById(R.id.bottomControlsLayout)
        transportControlsLayout = findViewById(R.id.transportControlsLayout)
        descriptionTextView = findViewById(R.id.descriptionTextView)
        youTubePlayerView = findViewById(R.id.youtube_player_view)
        youTubePlayerView?.applyEdgeToEdgeInsetsAtTop()
        //html5PlayerView = findViewById(R.id.html5_player_view)
        exoRewindButton = findViewById(R.id.exo_rew)
        exoForwardButton = findViewById(R.id.exo_ffwd)
        exoPauseButton = findViewById(com.google.android.exoplayer2.R.id.exo_pause)
        exoPlayButton = findViewById(com.google.android.exoplayer2.R.id.exo_play)
        youTubePlayerSeekBar = findViewById(R.id.youtube_player_seekbar)
        positionTextView = findViewById(R.id.positionTextView)
        durationTextView = findViewById(R.id.durationTextView)
        titleTextView = findViewById(R.id.title)
        subTitleTextView = findViewById(R.id.sub_title)
        backButton = findViewById(R.id.back_button)
        videoGlass = findViewById(R.id.video_glass)
        shareButton = findViewById(R.id.share_button)
        view = findViewById(android.R.id.content)
        if (backButton != null) {
            backButton!!.setOnClickListener {
                finish()
            }
        }
        updateTitleText()
        updateDescriptionText()
        exoPlayButton!!.setOnClickListener {
            if (youTubePlayer != null) {
                youTubePlayer!!.play()
            }
        }
        exoPauseButton!!.setOnClickListener {
            if (youTubePlayer != null) {
                youTubePlayer!!.pause()
            }
        }
        exoRewindButton!!.setOnClickListener {
            if (youTubePlayer != null) {
                youTubePlayer!!.seekTo(model.position.value!!.minus(15f))
            }
        }
        exoForwardButton!!.setOnClickListener {
            if (youTubePlayer != null) {
                youTubePlayer!!.seekTo(model.position.value!!.plus(15f))
            }
        }
        shareButton?.setOnClickListener { shareCurrentItem() }
        youTubePlayerSeekBar!!.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {

            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                if (youTubePlayer != null) {
                    isSeeking = true
                    youTubePlayer!!.pause()
                }
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                if (youTubePlayer != null) {
                    isSeeking = false
                    youTubePlayer!!.seekTo(seekBar!!.progress.toFloat())
                    youTubePlayer!!.play()
                }
            }
        })
        tintSeekBarProgress(youTubePlayerSeekBar!!, accentColorHtml)
        youTubePlayerView!!.setOnClickListener { view ->
            togglePlayerOverlay()
            true
        }
        if (view != null) {
            view!!.setOnClickListener { view ->
                togglePlayerOverlay()
                true
            }
        }
        if (videoGlass != null) {
            videoGlass!!.setOnClickListener { view ->
                togglePlayerOverlay()
                true
            }
        }

        if (youTubePlayerView != null) {
            // Hides YouTube's title bar, "More videos" pause overlay, end
            // screen and cards - see YouTubePlayerChrome for why this can't
            // be done with player parameters alone.
            YouTubePlayerChrome.hideYouTubeChrome(youTubePlayerView!!)
            val iFramePlayerOptions: IFramePlayerOptions = YouTubePlayerChrome.playerOptions(this)
            youTubePlayerView!!.initialize(
                object : AbstractYouTubePlayerListener() {
                    override fun onReady(@NonNull youTubePlayer: YouTubePlayer) {
                        this@VideoPlayerActivity.youTubePlayer = youTubePlayer
                        applyPlaybackSpeed()
                        updatePipParams()
                        youTubePlayer.addListener(object: YouTubePlayerListener {
                            override fun onApiChange(youTubePlayer: YouTubePlayer) {
                            }

                            override fun onCurrentSecond(
                                youTubePlayer: YouTubePlayer,
                                second: Float
                            ) {
                                model.position.value = second
                                val durationSeconds = model.duration.value ?: 0f
                                if (model.playbackState.value == PlaybackState.PLAYING && durationSeconds > 0f) {
                                    recordWatchHistory((second * 1000).toLong(), (durationSeconds * 1000).toLong())
                                }
                            }

                            override fun onError(
                                youTubePlayer: YouTubePlayer,
                                error: PlayerConstants.PlayerError
                            ) {
                                // Common for real YouTube content: age-restricted,
                                // region-blocked, or embedding disabled by the
                                // uploader. Surface it instead of crashing.
                                Toast.makeText(
                                    this@VideoPlayerActivity,
                                    "Couldn't play this video ($error)",
                                    Toast.LENGTH_LONG
                                ).show()
                                finish()
                            }

                            override fun onPlaybackQualityChange(
                                youTubePlayer: YouTubePlayer,
                                playbackQuality: PlayerConstants.PlaybackQuality
                            ) {
                            }

                            override fun onPlaybackRateChange(
                                youTubePlayer: YouTubePlayer,
                                playbackRate: PlayerConstants.PlaybackRate
                            ) {
                            }

                            override fun onReady(youTubePlayer: YouTubePlayer) {
                            }

                            override fun onStateChange(
                                youTubePlayer: YouTubePlayer,
                                state: PlayerConstants.PlayerState
                            ) {
                                // Belt and braces for WebViews where the
                                // end screen couldn't be styled away: keep
                                // the video hidden once it has ended.
                                youTubePlayerView?.visibility =
                                    if (state == PlayerConstants.PlayerState.ENDED) View.INVISIBLE else View.VISIBLE
                                isBuffering = state == PlayerConstants.PlayerState.BUFFERING
                                updatePlayPauseButtons(model.playbackState.value == PlaybackState.PLAYING)
                                when (state) {
                                    PlayerConstants.PlayerState.PLAYING -> {
                                        model.playbackState.value = PlaybackState.PLAYING
                                    }
                                    PlayerConstants.PlayerState.UNSTARTED -> {
                                        model.playbackState.value = PlaybackState.UNSTARTED
                                    }
                                    else -> {
                                        model.playbackState.value = PlaybackState.UNSTARTED
                                    }
                                }
                                if (state == PlayerConstants.PlayerState.PAUSED || state == PlayerConstants.PlayerState.ENDED) {
                                    val durationSeconds = model.duration.value ?: 0f
                                    val positionSeconds = if (state == PlayerConstants.PlayerState.ENDED) durationSeconds else model.position.value ?: 0f
                                    recordWatchHistory((positionSeconds * 1000).toLong(), (durationSeconds * 1000).toLong(), force = true)
                                }
                                // Play on through the queue.
                                if (state == PlayerConstants.PlayerState.ENDED) {
                                    model.nextInQueue?.let { playQueueItem(it) }
                                }
                            }

                            override fun onVideoDuration(
                                youTubePlayer: YouTubePlayer,
                                duration: Float
                            ) {
                                model.duration.value = duration
                            }

                            override fun onVideoId(youTubePlayer: YouTubePlayer, videoId: String) {

                            }

                            override fun onVideoLoadedFraction(
                                youTubePlayer: YouTubePlayer,
                                loadedFraction: Float
                            ) {
                            }

                        })
                        val videoId: String? = youTubeVideoId(youTubeUri ?: uri)
                        if (videoId != null) {
                            // A recreated activity resumes from its own saved
                            // state; a fresh one from the watch history.
                            if (restoredPositionSeconds > 0f) {
                                youTubePlayer.loadVideo(videoId, restoredPositionSeconds)
                            } else {
                                lifecycleScope.launch {
                                    val startSeconds = historyResumePositionMs() / 1000f
                                    youTubePlayer.loadVideo(videoId, startSeconds)
                                }
                            }
                        }

                    }
                },
                iFramePlayerOptions
            )
            lifecycle.addObserver(youTubePlayerView as YouTubePlayerView)

        }
    }

    /**
     * Shows the playing item's cover art (the episode's image, else its
     * show's) behind the player, e.g. for an audio-only Mux stream.
     */
    private fun showArtwork() {
        val imageUrl = model.enclosure.value?.consumable?.imageUrl
            ?.takeIf { it.startsWith("http") && !it.contains("via.placeholder.com") }
            ?: return
        listOf(R.id.artwork_background, R.id.artwork).forEach { id ->
            findViewById<ImageView>(id)?.let { view ->
                view.visibility = View.VISIBLE
                Picasso.get().load(imageUrl).into(view)
            }
        }
    }

    private fun hideArtwork() {
        listOf(R.id.artwork_background, R.id.artwork).forEach { id ->
            findViewById<ImageView>(id)?.visibility = View.GONE
        }
    }

    // Keeps the seek bar, position text and watch history up to date while
    // the ExoPlayer plays, like the YouTube player's onCurrentSecond().
    private val positionTicker = object : Runnable {
        override fun run() {
            val exoPlayer = player ?: return
            val durationMs = exoPlayer.duration.takeIf { it != C.TIME_UNSET && it > 0 }
            if (durationMs != null) {
                model.duration.value = durationMs / 1000f
            }
            if (!isSeeking) {
                model.position.value = exoPlayer.currentPosition / 1000f
            }
            if (exoPlayer.isPlaying && durationMs != null) {
                recordWatchHistory(exoPlayer.currentPosition, durationMs)
            }
            positionHandler.postDelayed(this, POSITION_TICK_MS)
        }
    }

    private fun startPositionTicker() {
        positionHandler.removeCallbacks(positionTicker)
        positionHandler.post(positionTicker)
    }

    private fun stopPositionTicker() {
        positionHandler.removeCallbacks(positionTicker)
    }

    /**
     * Plays an HLS (m3u8) stream - Space Play's Mux videos and audio - with
     * the same controls and behaviour as the YouTube player: the overlay
     * with show/episode titles, description, share, ±15 s, play/pause and a
     * seek bar with position and duration, tap to show/hide, resuming from
     * saved state or the watch history, and an error toast.
     */
    @SuppressLint("ClickableViewAccessibility")
    private fun initializeM3u8Player(uri: Uri) {
        setContentView(R.layout.activity_video_player_m3u8)
        playerControlsLayout = findViewById(R.id.playerControlsLayout)
        applySystemBarInsetsPadding(playerControlsLayout!!)
        topControlsLayout = findViewById(R.id.topControlsLayout)
        bottomControlsLayout = findViewById(R.id.bottomControlsLayout)
        transportControlsLayout = findViewById(R.id.transportControlsLayout)
        descriptionTextView = findViewById(R.id.descriptionTextView)
        playerView = findViewById(R.id.player_view)
        playerView?.applyEdgeToEdgeInsetsAtTop()
        exoRewindButton = transportControlsLayout!!.findViewById(R.id.exo_rew)
        exoForwardButton = transportControlsLayout!!.findViewById(R.id.exo_ffwd)
        exoPauseButton = transportControlsLayout!!.findViewById(com.google.android.exoplayer2.R.id.exo_pause)
        exoPlayButton = transportControlsLayout!!.findViewById(com.google.android.exoplayer2.R.id.exo_play)
        youTubePlayerSeekBar = findViewById(R.id.youtube_player_seekbar)
        positionTextView = findViewById(R.id.positionTextView)
        durationTextView = findViewById(R.id.durationTextView)
        titleTextView = findViewById(R.id.title)
        subTitleTextView = findViewById(R.id.sub_title)
        backButton = findViewById(R.id.back_button)
        videoGlass = findViewById(R.id.video_glass)
        shareButton = findViewById(R.id.share_button)
        castStatusTextView = findViewById(R.id.cast_status)
        view = findViewById(android.R.id.content)

        backButton?.setOnClickListener { finish() }
        updateTitleText()
        updateDescriptionText()
        shareButton?.setOnClickListener { shareCurrentItem() }
        exoPlayButton!!.setOnClickListener {
            if (isCasting) castBinding?.play() else playM3u8()
        }
        exoPauseButton!!.setOnClickListener {
            if (isCasting) {
                castBinding?.pause()
            } else {
                player?.pause()
                updateM3u8PlayPauseState()
            }
        }
        exoRewindButton!!.setOnClickListener { seekBy(-SEEK_STEP_MS) }
        exoForwardButton!!.setOnClickListener { seekBy(SEEK_STEP_MS) }
        youTubePlayerSeekBar!!.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    positionTextView?.text = formatDuration(progress * 1000L)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                if (isCasting) {
                    isSeeking = true
                    return
                }
                val exoPlayer = player ?: return
                isSeeking = true
                playingBeforeSeek = exoPlayer.playWhenReady &&
                    exoPlayer.playbackState != Player.STATE_ENDED
                exoPlayer.pause()
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                isSeeking = false
                if (isCasting) {
                    castBinding?.seekTo(seekBar!!.progress * 1000L)
                    model.position.value = seekBar!!.progress.toFloat()
                    return
                }
                val exoPlayer = player ?: return
                exoPlayer.seekTo(seekBar!!.progress * 1000L)
                model.position.value = seekBar.progress.toFloat()
                if (playingBeforeSeek) exoPlayer.play()
                updateM3u8PlayPauseState()
            }
        })
        tintSeekBarProgress(youTubePlayerSeekBar!!, accentColorHtml)
        listOf<View?>(playerView, videoGlass, view).forEach {
            it?.setOnClickListener { togglePlayerOverlay() }
        }

        // Let the cover art behind the player show through until (and, for
        // an audio-only stream, instead of) the first video frame.
        playerView!!.setShutterBackgroundColor(Color.TRANSPARENT)
        showArtwork()
        m3u8Uri = uri
        // A recreated activity resumes from its own saved state; a fresh one
        // from the watch history.
        if (restoredPositionSeconds > 0f) {
            startM3u8(uri, (restoredPositionSeconds * 1000).toLong())
        } else {
            lifecycleScope.launch {
                val startMs = historyResumePositionMs()
                if (player == null && m3u8Uri == uri) {
                    startM3u8(uri, startMs)
                }
            }
        }
    }

    /**
     * Starts the m3u8 stream at [startMs]: on the TV when a Cast session is on (Space Play), else
     * in the app. Casting is bound only now, once the start position is known, so a session that's
     * already on picks the video up from there.
     */
    private fun startM3u8(uri: Uri, startMs: Long) {
        m3u8ResumePositionMs = startMs
        m3u8ResumePlaying = true
        val cast = Cast.controller(this)
        if (cast != null && castBinding == null) {
            findViewById<ViewGroup>(R.id.cast_button_container)
                ?.takeIf { it.childCount == 0 }
                ?.let { cast.addCastButton(it) }
            castBinding = cast.bindPlayer(this, castHost)
        }
        if (!isCasting) createM3u8Player(uri, startMs, true)
    }

    /** What casting needs from this player, and how it hands over to and back from the TV. */
    private val castHost = object : CastPlayerHost {
        override fun castMedia(): CastMedia? {
            val uri = m3u8Uri ?: return null
            val enclosure = model.enclosure.value ?: return null
            val consumable = enclosure.consumable
            val playable = consumable as? PlayableCreativeNode
            val episodeName = consumable?.name?.takeIf { it.isNotBlank() }
                ?: enclosure.name.takeIf { it.isNotBlank() } ?: ""
            val showName = consumable?.belongsTo?.name?.takeIf { it.isNotBlank() }
            val description = enclosure.description?.takeIf { it.isNotBlank() }
                ?: consumable?.description?.takeIf { it.isNotBlank() }
            val url = uri.toString()
            val type = enclosure.contentType
            val isHls = url.contains(".m3u8") || type.contains("hls", ignoreCase = true) ||
                type.contains("mpegurl", ignoreCase = true)
            val durationMs = model.duration.value?.takeIf { it > 0f }?.let { (it * 1000).toLong() }
                ?: playable?.duration?.takeIf { it > 0 }?.let { it * 1000 }
            return CastMedia(
                contentId = consumable?.uri?.takeIf { it.isNotBlank() } ?: url,
                url = url,
                contentType = if (isHls) "application/x-mpegURL" else type.ifBlank { "video/mp4" },
                title = episodeName,
                subtitle = showName,
                description = description,
                imageUrl = consumable?.imageUrl
                    ?.takeIf { it.startsWith("http") && !it.contains("via.placeholder.com") },
                durationMs = durationMs,
                availableUntil = playable?.availableUntil,
                isAvailable = playable?.let { !it.isUpcoming && !it.isExpired } ?: true,
            )
        }

        override fun localPositionMs(): Long = player?.currentPosition ?: m3u8ResumePositionMs

        override fun isLocalPlaying(): Boolean =
            player?.let { it.playWhenReady && it.playbackState != Player.STATE_ENDED } ?: m3u8ResumePlaying

        override fun onCastStarted(status: String) {
            flushWatchHistory()
            // releasePlayer() keeps where the phone was in m3u8ResumePositionMs.
            releasePlayer()
            showArtwork()
            castStatusTextView?.text = status
            castStatusTextView?.visibility = View.VISIBLE
            showPlayerOverlay()
            // No speed, subtitles, quality or picture in picture while the TV plays.
            updateSecondaryButtons()
            updatePipParams()
        }

        override fun onRemoteState(positionMs: Long, durationMs: Long, playing: Boolean, ended: Boolean) {
            if (durationMs > 0) model.duration.value = durationMs / 1000f
            if (!isSeeking) model.position.value = positionMs / 1000f
            val state = if (playing && !ended) PlaybackState.PLAYING else PlaybackState.PAUSED
            if (model.playbackState.value != state) model.playbackState.value = state
            updatePlayPauseButtons(playing && !ended)
            if (durationMs > 0) {
                if (ended) recordWatchHistory(durationMs, durationMs, force = true)
                else if (playing) recordWatchHistory(positionMs, durationMs)
            }
        }

        override fun onCastEnded(positionMs: Long, playing: Boolean) {
            castStatusTextView?.visibility = View.GONE
            updateSecondaryButtons()
            val durationMs = ((model.duration.value ?: 0f) * 1000).toLong()
            if (positionMs > 0 && durationMs > 0) recordWatchHistory(positionMs, durationMs, force = true)
            m3u8ResumePositionMs = positionMs
            m3u8ResumePlaying = playing
            // Play on in the app from where the TV was; if the app isn't showing, onStart() will.
            if (!isFinishing && lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                m3u8Uri?.let { createM3u8Player(it, positionMs, playing) }
            }
        }

        override fun onCastRefused(message: String) {
            Toast.makeText(this@VideoPlayerActivity, message, Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Builds the ExoPlayer for an HLS stream, starting at [startMs]. Called
     * when the player view is set up and again when the activity returns
     * after onStop() released the player, so the controls always have a
     * player to act on.
     */
    private fun createM3u8Player(uri: Uri, startMs: Long, playWhenReady: Boolean) {
        releasePlayer()
        val selector = DefaultTrackSelector(this)
        trackSelector = selector
        val exoPlayer = SimpleExoPlayer.Builder(this).setTrackSelector(selector).build()
        player = exoPlayer
        applyTrackPreferences()
        applyPlaybackSpeed()
        playerView!!.player = exoPlayer
        // The bug over the video's own picture (Spacify content only), in place of a burned-in watermark.
        PlayBugOverlay.attach(lifecycleScope, playerView!!, exoPlayer)
        val mediaItem = MediaItem.fromUri(uri)
        val dataSourceFactory: DataSource.Factory =
            DefaultDataSourceFactory(this, Util.getUserAgent(this, "Skyloft"), band_width_meter)
        mediaSource = HlsMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem)
        player!!.addListener(object: Player.Listener {
            override fun onRenderedFirstFrame() {
                // A video track: the picture replaces the cover art.
                hideArtwork()
                hasVideoFrame = true
                updatePipParams()
                updateSecondaryButtons()
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    videoAspectRatio = Rational(
                        (videoSize.width * videoSize.pixelWidthHeightRatio).toInt(),
                        videoSize.height
                    )
                    updatePipParams()
                }
            }

            @Suppress("DEPRECATION")
            override fun onTracksChanged(
                trackGroups: com.google.android.exoplayer2.source.TrackGroupArray,
                trackSelections: com.google.android.exoplayer2.trackselection.TrackSelectionArray
            ) {
                updateSecondaryButtons()
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                updateM3u8PlayPauseState()
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (!isPlaying) {
                    player?.let {
                        if (it.currentPosition > 0 && it.duration > 0) {
                            recordWatchHistory(it.currentPosition, it.duration, force = true)
                        }
                    }
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                updateM3u8PlayPauseState()
                if (playbackState == Player.STATE_ENDED) {
                    // Finished: mark the episode as watched, then play on
                    // through the queue, or show the controls so the user
                    // can replay or go back.
                    player?.let {
                        if (it.duration > 0) {
                            model.position.value = it.duration / 1000f
                            recordWatchHistory(it.duration, it.duration, force = true)
                        }
                    }
                    val next = model.nextInQueue
                    if (next != null) {
                        playQueueItem(next)
                    } else if (!isInPictureInPictureMode) {
                        showPlayerOverlay()
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                Toast.makeText(
                    this@VideoPlayerActivity,
                    "Couldn't play this video (${error.errorCodeName})",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }
        })
        player!!.setMediaSource(mediaSource as MediaSource)
        if (startMs > 0) player!!.seekTo(startMs)
        player!!.playWhenReady = playWhenReady
        player!!.prepare()
        updateM3u8PlayPauseState()
        startPositionTicker()
    }

    // Plays the m3u8 stream, from the start again if it had finished.
    private fun playM3u8() {
        val exoPlayer = player ?: return
        if (exoPlayer.playbackState == Player.STATE_ENDED) exoPlayer.seekTo(0)
        if (exoPlayer.playbackState == Player.STATE_IDLE) exoPlayer.prepare()
        exoPlayer.play()
        updateM3u8PlayPauseState()
    }

    // The play/pause button follows what the player is meant to do
    // (playWhenReady), not whether frames are moving right now: while it
    // buffers after a seek it still shows pause, and once the stream has
    // ended it shows play.
    private fun updateM3u8PlayPauseState() {
        val exoPlayer = player ?: return
        val playing = exoPlayer.playWhenReady &&
            exoPlayer.playbackState != Player.STATE_ENDED &&
            exoPlayer.playbackState != Player.STATE_IDLE
        // Same rule as the PlayerView's spinner (show_buffering="when_playing").
        isBuffering = !isCasting && exoPlayer.playWhenReady &&
            exoPlayer.playbackState == Player.STATE_BUFFERING
        updatePlayPauseButtons(playing)
        val state = if (playing) PlaybackState.PLAYING else PlaybackState.PAUSED
        if (model.playbackState.value != state) model.playbackState.value = state
    }

    // Neither button shows while the loading spinner does (isBuffering).
    private fun updatePlayPauseButtons(playing: Boolean) {
        exoPauseButton?.visibility = if (playing && !isBuffering) View.VISIBLE else View.GONE
        exoPlayButton?.visibility = if (!playing && !isBuffering) View.VISIBLE else View.GONE
    }

    private fun seekBy(deltaMs: Long) {
        if (isCasting) {
            val durationMs = ((model.duration.value ?: 0f) * 1000).toLong()
            var target = ((model.position.value ?: 0f) * 1000).toLong() + deltaMs
            target = target.coerceAtLeast(0)
            if (durationMs > 0) target = target.coerceAtMost(durationMs)
            castBinding?.seekTo(target)
            model.position.value = target / 1000f
            return
        }
        val exoPlayer = player ?: return
        val durationMs = exoPlayer.duration.takeIf { it != C.TIME_UNSET && it > 0 }
        var target = (exoPlayer.currentPosition + deltaMs).coerceAtLeast(0)
        if (durationMs != null) target = target.coerceAtMost(durationMs)
        exoPlayer.seekTo(target)
        model.position.value = target / 1000f
    }

    private fun initializeHTML5Player(uri: Uri) {
        setContentView(R.layout.activity_video_player_youtube)
        playerControlsLayout = findViewById(R.id.playerControlsLayout)
        applySystemBarInsetsPadding(playerControlsLayout!!)
        topControlsLayout = findViewById(R.id.topControlsLayout)
        bottomControlsLayout = findViewById(R.id.bottomControlsLayout)
        transportControlsLayout = findViewById(R.id.transportControlsLayout)
        descriptionTextView = findViewById(R.id.descriptionTextView)
        youTubePlayerView = findViewById(R.id.youtube_player_view)
        youTubePlayerView?.applyEdgeToEdgeInsetsAtTop()
        //html5PlayerView = findViewById(R.id.html5_player_view)
        exoRewindButton = findViewById(R.id.exo_rew)
        exoForwardButton = findViewById(R.id.exo_ffwd)
        exoPauseButton = findViewById(com.google.android.exoplayer2.R.id.exo_pause)
        exoPlayButton = findViewById(com.google.android.exoplayer2.R.id.exo_play)
        youTubePlayerSeekBar = findViewById(R.id.youtube_player_seekbar)
        positionTextView = findViewById(R.id.positionTextView)
        durationTextView = findViewById(R.id.durationTextView)
        titleTextView = findViewById(R.id.title)
        subTitleTextView = findViewById(R.id.sub_title)
        backButton = findViewById(R.id.back_button)
        videoGlass = findViewById(R.id.video_glass)
        shareButton = findViewById(R.id.share_button)
        view = findViewById(android.R.id.content)
        if (backButton != null) {
            backButton!!.setOnClickListener {
                finish()
            }
        }
        if (titleTextView != null) {
            if (model.enclosure.value != null) {
                titleTextView!!.text = model.enclosure.value!!.name
            }
        }
        if (subTitleTextView != null) {
            if (model.enclosure.value != null) {
                subTitleTextView!!.text = model.enclosure.value!!.name
            }
        }
        updateDescriptionText()
        exoPlayButton!!.setOnClickListener {
            if (youTubePlayer != null) {
                youTubePlayer!!.play()
            }
        }
        exoPauseButton!!.setOnClickListener {
            if (youTubePlayer != null) {
                youTubePlayer!!.pause()
            }
        }
        exoRewindButton!!.setOnClickListener {
            if (youTubePlayer != null) {
                youTubePlayer!!.seekTo(model.position.value!!.minus(15f))
            }
        }
        exoForwardButton!!.setOnClickListener {
            if (youTubePlayer != null) {
                youTubePlayer!!.seekTo(model.position.value!!.plus(15f))
            }
        }
        shareButton!!.setOnClickListener {
            val share = Intent(Intent.ACTION_SEND)
            share.type = "text/plain"
            share.addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT)

            // Add data to the intent, the receiving app will decide
            // what to do with it.

            // Add data to the intent, the receiving app will decide
            // what to do with it.
            if (model.enclosure.value != null) {
                share.putExtra(Intent.EXTRA_SUBJECT, model.enclosure.value!!.name)
                share.putExtra(
                    Intent.EXTRA_TEXT,
                    "https://open.skyloft.nu/video/" + model.enclosure.value!!.id
                )
                startActivity(Intent.createChooser(share, "Share link!"));
            }
        }
        if (view != null) {
            view!!.setOnClickListener { view ->
                togglePlayerOverlay()
                true
            }
        }
        if (videoGlass != null) {
            videoGlass!!.setOnClickListener { view ->
                togglePlayerOverlay()
                true
            }
        }

        if (html5PlayerView != null) {
            // TODO Add events here
        }
    }


    // ---- Queue, secondary controls and picture in picture ------------------------------

    /**
     * Finds and wires what every player layout shares under and around the
     * seek bar: previous/next episode, the secondary icons (speed, subtitles,
     * quality, picture in picture) and "More episodes" / "Discover more".
     */
    private fun bindExtraControls() {
        prevTrackButton = findViewById(R.id.prev_track_button)
        nextTrackButton = findViewById(R.id.next_track_button)
        speedButton = findViewById(R.id.speed_button)
        subtitlesButton = findViewById(R.id.subtitles_button)
        qualityButton = findViewById(R.id.quality_button)
        pipButton = findViewById(R.id.pip_button)
        moreEpisodesButton = findViewById(R.id.more_episodes_button)
        discoverMoreButton = findViewById(R.id.discover_more_button)

        prevTrackButton?.setOnClickListener { model.previousInQueue?.let { playQueueItem(it) } }
        nextTrackButton?.setOnClickListener { model.nextInQueue?.let { playQueueItem(it) } }
        speedButton?.setOnClickListener { showSpeedMenu(it) }
        subtitlesButton?.setOnClickListener { showSubtitlesMenu(it) }
        qualityButton?.setOnClickListener { showQualityMenu(it) }
        pipButton?.setOnClickListener { enterPip() }
        moreEpisodesButton?.setOnClickListener { showMoreEpisodes() }
        discoverMoreButton?.setOnClickListener { showDiscoverMore() }
        layoutActionsRow()
        updateQueueButtons()
        updateSecondaryButtons()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (!isInPictureInPictureMode) layoutActionsRow()
    }

    /** Stacks the icons above the buttons, or puts them on one row on a short screen. */
    private fun layoutActionsRow() {
        val row = findViewById<LinearLayout>(R.id.actionsRow) ?: return
        val icons = findViewById<View>(R.id.secondaryControlsLayout) ?: return
        val pills = findViewById<View>(R.id.pillButtonsLayout) ?: return
        val density = resources.displayMetrics.density
        val iconEdge = (-12 * density).toInt()
        row.removeAllViews()
        if (resources.configuration.screenHeightDp < SHORT_SCREEN_HEIGHT_DP) {
            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = android.view.Gravity.CENTER_VERTICAL
            row.addView(pills, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(icons, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { marginEnd = iconEdge })
        } else {
            row.orientation = LinearLayout.VERTICAL
            row.addView(icons, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = (4 * density).toInt()
                marginEnd = iconEdge
            })
            row.addView(pills, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = (8 * density).toInt() })
        }
    }

    /** Previous/next are dimmed at the ends of the queue and hidden without one. */
    private fun updateQueueButtons() {
        val queue = model.queue.value.orEmpty()
        val hasQueue = queue.size > 1
        listOf(prevTrackButton to model.previousInQueue, nextTrackButton to model.nextInQueue).forEach { (button, episode) ->
            button ?: return@forEach
            button.visibility = if (hasQueue) View.VISIBLE else View.INVISIBLE
            button.isEnabled = episode != null
            button.alpha = if (episode != null) 1f else 0.35f
        }
        moreEpisodesButton?.visibility = if (hasQueue) View.VISIBLE else View.GONE
        val canDiscover = model.otherSeasons.value.orEmpty().isNotEmpty() ||
            model.show.value?.slug?.isNotBlank() == true
        discoverMoreButton?.visibility = if (canDiscover) View.VISIBLE else View.GONE
        updatePipParams()
    }

    /** Shows the icons the current player can act on. */
    private fun updateSecondaryButtons() {
        val hls = playerKind == PlayerKind.M3U8
        speedButton?.visibility =
            if (playerKind == PlayerKind.YOUTUBE || (hls && !isCasting)) View.VISIBLE else View.GONE
        subtitlesButton?.visibility = if (hls && !isCasting && subtitleLanguages().isNotEmpty()) View.VISIBLE else View.GONE
        subtitlesButton?.alpha = if (subtitleLanguage != null) 1f else 0.6f
        qualityButton?.visibility = if (hls && !isCasting && videoHeights().size > 1) View.VISIBLE else View.GONE
        pipButton?.visibility = if (pipSupported && canEnterPip()) View.VISIBLE else View.GONE
    }

    private fun episodeDetail(episode: Episode, index: Int, currentIndex: Int): String = when {
        index == currentIndex -> getString(R.string.player_now_playing)
        currentIndex >= 0 && index == currentIndex + 1 -> getString(R.string.player_up_next)
        episode.duration > 0 -> formatDuration(episode.duration * 1000)
        else -> episode.show?.name ?: ""
    }

    /** "More episodes": the queue, with the playing episode marked. */
    private fun showMoreEpisodes() {
        val queue = model.queue.value.orEmpty()
        val current = model.queueIndex.value ?: -1
        val entries = queue.mapIndexed { index, episode ->
            PlayerSheetEntry.Item(episode, episodeDetail(episode, index, current), index == current)
        }
        val title = model.show.value?.name?.takeIf { it.isNotBlank() }
            ?.let { "${getString(R.string.player_more_episodes)} · $it" }
            ?: getString(R.string.player_more_episodes)
        showPlayerEpisodesSheet(this, title, entries) { playQueueItem(it) }
    }

    /** "Discover more": the show's other seasons, and the show's own page. */
    private fun showDiscoverMore() {
        val entries = mutableListOf<PlayerSheetEntry>()
        model.show.value?.takeIf { it.slug.isNotBlank() }?.let { show ->
            entries.add(PlayerSheetEntry.Header(getString(R.string.player_open_show, show.name)) { openShow() })
        }
        for (season in model.otherSeasons.value.orEmpty()) {
            entries.add(PlayerSheetEntry.Header(season.name))
            PlayQueue.playable(season.episodes).forEachIndexed { index, episode ->
                entries.add(PlayerSheetEntry.Item(episode, episodeDetail(episode, index, -1), false))
            }
        }
        showPlayerEpisodesSheet(this, getString(R.string.player_discover_more), entries) { episode ->
            // Another season: it becomes the queue.
            val season = model.otherSeasons.value.orEmpty().firstOrNull { s -> s.episodes.any { PlayQueue.sameEpisode(it, episode) } }
            if (season != null) {
                model.queue.value = PlayQueue.playable(season.episodes)
                model.otherSeasons.value = model.show.value?.seasons
                    ?.filter { it !== season && PlayQueue.playable(it.episodes).isNotEmpty() }
                    .orEmpty()
            }
            playQueueItem(episode)
        }
    }

    /** The show's page in the app; a playing video goes on in picture in picture. */
    private fun openShow() {
        val show = model.show.value ?: return
        val playing = model.playbackState.value == PlaybackState.PLAYING
        if (playing && canEnterPip()) enterPip()
        val intent = Intent(this, MainActivity::class.java)
        intent.data = Uri.parse("stadius:show:" + show.slug)
        if (isInPictureInPictureMode) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }

    // ---- Speed, subtitles and quality ------------------------------------------------

    private fun showSpeedMenu(anchor: View) {
        val menu = PopupMenu(this, anchor)
        PLAYBACK_SPEEDS.forEachIndexed { index, speed ->
            val label = if (speed == 1f) getString(R.string.player_speed_normal) else formatSpeed(speed)
            menu.menu.add(0, index, index, label).apply {
                isCheckable = true
                isChecked = speed == playbackSpeed
            }
        }
        menu.menu.setGroupCheckable(0, true, true)
        menu.setOnMenuItemClickListener { item ->
            playbackSpeed = PLAYBACK_SPEEDS[item.itemId]
            applyPlaybackSpeed()
            true
        }
        menu.show()
    }

    private fun formatSpeed(speed: Float): String =
        (if (speed % 1f == 0f) speed.toInt().toString() else speed.toString().trimEnd('0')) + "×"

    private fun applyPlaybackSpeed() {
        player?.setPlaybackSpeed(playbackSpeed)
        youTubePlayer?.setPlaybackRate(
            when (playbackSpeed) {
                0.5f -> PlayerConstants.PlaybackRate.RATE_0_5
                0.75f -> PlayerConstants.PlaybackRate.RATE_0_75
                1.25f -> PlayerConstants.PlaybackRate.RATE_1_25
                1.5f -> PlayerConstants.PlaybackRate.RATE_1_5
                2f -> PlayerConstants.PlaybackRate.RATE_2
                else -> PlayerConstants.PlaybackRate.RATE_1
            }
        )
    }

    @Suppress("DEPRECATION")
    private fun trackFormats(type: (String?) -> Boolean): List<com.google.android.exoplayer2.Format> {
        val groups = player?.currentTrackGroups ?: return emptyList()
        return (0 until groups.length).flatMap { g ->
            val group = groups[g]
            (0 until group.length).map { group.getFormat(it) }
        }.filter { type(it.sampleMimeType) || type(it.containerMimeType) }
    }

    /** The stream's subtitle languages ("und" when a track names none). */
    private fun subtitleLanguages(): List<String> =
        trackFormats { MimeTypes.isText(it) }.map { it.language ?: "und" }.distinct()

    private fun videoHeights(): List<Int> =
        trackFormats { MimeTypes.isVideo(it) }.map { it.height }.filter { it > 0 }.distinct().sortedDescending()

    private fun languageLabel(language: String): String =
        if (language == "und") getString(R.string.player_subtitles)
        else Locale.forLanguageTag(language).getDisplayLanguage(Locale.getDefault())
            .replaceFirstChar { it.titlecase(Locale.getDefault()) }

    private fun showSubtitlesMenu(anchor: View) {
        val languages = subtitleLanguages()
        val menu = PopupMenu(this, anchor)
        menu.menu.add(0, 0, 0, getString(R.string.player_subtitles_off)).apply {
            isCheckable = true
            isChecked = subtitleLanguage == null
        }
        languages.forEachIndexed { index, language ->
            menu.menu.add(0, index + 1, index + 1, languageLabel(language)).apply {
                isCheckable = true
                isChecked = language == subtitleLanguage
            }
        }
        menu.menu.setGroupCheckable(0, true, true)
        menu.setOnMenuItemClickListener { item ->
            subtitleLanguage = if (item.itemId == 0) null else languages[item.itemId - 1]
            applyTrackPreferences()
            updateSecondaryButtons()
            true
        }
        menu.show()
    }

    private fun showQualityMenu(anchor: View) {
        val heights = videoHeights()
        val menu = PopupMenu(this, anchor)
        menu.menu.add(0, 0, 0, getString(R.string.player_quality_auto)).apply {
            isCheckable = true
            isChecked = maxVideoHeight == null
        }
        heights.forEachIndexed { index, height ->
            menu.menu.add(0, index + 1, index + 1, "${height}p").apply {
                isCheckable = true
                isChecked = height == maxVideoHeight
            }
        }
        menu.menu.setGroupCheckable(0, true, true)
        menu.setOnMenuItemClickListener { item ->
            maxVideoHeight = if (item.itemId == 0) null else heights[item.itemId - 1]
            applyTrackPreferences()
            true
        }
        menu.show()
    }

    /** Applies the picked subtitles and quality to the HLS player's track selection. */
    private fun applyTrackPreferences() {
        val selector = trackSelector ?: return
        val exoPlayer = player ?: return
        val builder = selector.buildUponParameters()
        val textRenderer = (0 until exoPlayer.rendererCount).firstOrNull { exoPlayer.getRendererType(it) == C.TRACK_TYPE_TEXT }
        val language = subtitleLanguage
        if (textRenderer != null) builder.setRendererDisabled(textRenderer, language == null)
        if (language != null) {
            builder.setPreferredTextLanguage(language.takeIf { it != "und" })
            builder.setSelectUndeterminedTextLanguage(true)
        }
        val height = maxVideoHeight
        if (height == null) {
            builder.clearVideoSizeConstraints()
            builder.setForceHighestSupportedBitrate(false)
        } else {
            builder.setMaxVideoSize(Int.MAX_VALUE, height)
            builder.setForceHighestSupportedBitrate(true)
        }
        selector.setParameters(builder)
    }

    // ---- Picture in picture ----------------------------------------------------------

    /** Whether there's a picture to show in the small window: never for audio or while casting. */
    private fun canEnterPip(): Boolean = pipSupported && !isCasting && when (playerKind) {
        PlayerKind.YOUTUBE -> youTubePlayer != null
        PlayerKind.M3U8 -> player != null && hasVideoFrame
        else -> false
    }

    private fun pipAction(control: Int, icon: Int, title: Int, enabled: Boolean = true): RemoteAction {
        val intent = Intent(ACTION_PIP_CONTROL).setPackage(packageName).putExtra(EXTRA_PIP_CONTROL, control)
        val pending = PendingIntent.getBroadcast(
            this, control, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return RemoteAction(Icon.createWithResource(this, icon), getString(title), getString(title), pending)
            .apply { isEnabled = enabled }
    }

    private fun buildPipParams(): PictureInPictureParams {
        val playing = model.playbackState.value == PlaybackState.PLAYING
        val actions = mutableListOf<RemoteAction>()
        val hasQueue = model.queue.value.orEmpty().size > 1
        if (hasQueue) actions.add(pipAction(PIP_PREVIOUS, R.drawable.ic_skip_to_prev, R.string.player_previous_episode, model.previousInQueue != null))
        actions.add(
            if (playing) pipAction(PIP_PAUSE, R.drawable.ic_pause, R.string.player_pause)
            else pipAction(PIP_PLAY, R.drawable.ic_play, R.string.player_play)
        )
        if (hasQueue) actions.add(pipAction(PIP_NEXT, R.drawable.ic_skip_to_next, R.string.player_next_episode, model.nextInQueue != null))
        val builder = PictureInPictureParams.Builder().setActions(actions)
        videoAspectRatio?.let { ratio ->
            val clamped = when {
                ratio.toFloat() < PIP_MIN_ASPECT.toFloat() -> PIP_MIN_ASPECT
                ratio.toFloat() > PIP_MAX_ASPECT.toFloat() -> PIP_MAX_ASPECT
                else -> ratio
            }
            builder.setAspectRatio(clamped)
        }
        val videoView: View? = playerView ?: youTubePlayerView
        if (videoView != null) {
            val hint = Rect()
            if (videoView.getGlobalVisibleRect(hint)) builder.setSourceRectHint(hint)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Android 12+: going home while a video plays opens it in picture in picture.
            builder.setAutoEnterEnabled(playing && canEnterPip())
            builder.setSeamlessResizeEnabled(true)
        }
        return builder.build()
    }

    private fun updatePipParams() {
        pipButton?.visibility = if (pipSupported && canEnterPip()) View.VISIBLE else View.GONE
        if (!pipSupported || isFinishing) return
        try {
            setPictureInPictureParams(buildPipParams())
        } catch (_: IllegalStateException) {
        } catch (_: IllegalArgumentException) {
        }
    }

    private fun enterPip() {
        if (!canEnterPip() || isInPictureInPictureMode) return
        try {
            enterPictureInPictureMode(buildPipParams())
        } catch (_: IllegalStateException) {
        } catch (_: IllegalArgumentException) {
        }
    }

    // Before Android 12 there's no auto-enter: going home while a video plays opens it here.
    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S &&
            model.playbackState.value == PlaybackState.PLAYING
        ) {
            enterPip()
        }
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        val root = findViewById<ViewGroup>(android.R.id.content)?.getChildAt(0)
        if (isInPictureInPictureMode) {
            // Only the picture: no controls, no padding around it.
            if (playerControlsVisibilityTimer != null && isOverlayTimerActive) {
                playerControlsVisibilityTimer!!.cancel()
                isOverlayTimerActive = false
            }
            playerControlsLayout?.animate()?.cancel()
            playerControlsLayout?.visibility = View.GONE
            root?.let {
                savedRootPadding = Rect(it.paddingLeft, it.paddingTop, it.paddingRight, it.paddingBottom)
                it.setPadding(0, 0, 0, 0)
            }
        } else {
            savedRootPadding?.let { root?.setPadding(it.left, it.top, it.right, it.bottom) }
            savedRootPadding = null
            // The window's close button: stop playing (onStop() has released the player).
            if (lifecycle.currentState == Lifecycle.State.CREATED) {
                finish()
                return
            }
            layoutActionsRow()
            showPlayerOverlay()
        }
    }
}
