package se.stadius.app.features.player

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.annotation.NonNull
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.Observer
import androidx.media3.cast.CastPlayer
import androidx.media3.cast.SessionAvailabilityListener
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultDataSourceFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.SimpleExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.upstream.DefaultBandwidthMeter
import androidx.media3.exoplayer.upstream.DefaultBandwidthMeter.Builder
import androidx.media3.ui.PlayerView
import androidx.mediarouter.app.MediaRouteButton
import androidx.preference.PreferenceManager
import com.google.android.gms.cast.MediaInfo
import com.google.android.gms.cast.MediaLoadRequestData
import com.google.android.gms.cast.MediaMetadata
import com.google.android.gms.cast.MediaQueueItem
import com.google.android.gms.cast.framework.CastButtonFactory
import com.google.android.gms.cast.framework.CastContext
import com.google.android.gms.cast.framework.CastSession
import com.google.android.gms.cast.framework.CastState
import com.google.android.gms.cast.framework.CastStateListener
import com.google.android.gms.cast.framework.SessionManager
import com.google.android.gms.cast.framework.SessionManagerListener
import com.google.android.gms.common.images.WebImage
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
import se.stadius.app.R
import se.stadius.app.models.Enclosure
import se.stadius.app.ui.component.HTML5PlayerView
import se.stadius.app.utils.formatDuration
import java.util.*
import kotlin.time.ExperimentalTime


class VideoPlayerActivity : AppCompatActivity() {
    private var mCastPlayer: CastPlayer? = null
    private var mCastSession: CastSession? = null
    private lateinit var mMediaRouteButton: MediaRouteButton
    private lateinit var mCastContext: CastContext
    private var backButton: ImageButton? = null
    private var player: ExoPlayer? = null
    private var playerView: PlayerView? = null
    private var mediaSource: MediaSource? = null
    private var model: VideoPlayerViewModel = VideoPlayerViewModel()
    private var youTubePlayerView: YouTubePlayerView? = null
    private var html5PlayerView: HTML5PlayerView? = null
    private var playerControlsLayout: LinearLayout? = null
    private var playerControlsVisibilityTimer: Timer? = null
    private var exoRewindButton: ImageButton? = null
    private var exoForwardButton: ImageButton? = null
    private var exoPlayButton: ImageButton? = null
    private var exoPauseButton: ImageButton? = null
    private var youTubePlayer: YouTubePlayer? = null
    private var youTubePlayerSeekBar: SeekBar? = null
    private var isOverlayTimerActive: Boolean = false
    private var isSeeking: Boolean = false
    private var positionTextView: TextView? = null
    private var titleTextView: TextView? = null
    private var subTitleTextView: TextView? = null
    private var shareButton: ImageButton? = null
    private var videoGlass: RelativeLayout? = null
    private var view: View? = null
    private var accentColorHtml: String = "#ffffff"

    private lateinit var mSessionManager: SessionManager
    private val mSessionManagerListener: SessionManagerListener<CastSession> =
        SessionManagerListenerImpl()

    private inner class SessionManagerListenerImpl : SessionManagerListener<CastSession> {
        override fun onSessionStarting(session: CastSession) {}

        override fun onSessionStarted(session: CastSession, sessionId: String) {
            invalidateOptionsMenu()
        }

        override fun onSessionStartFailed(session: CastSession, error: Int) {
            val castReasonCode = mCastContext.getCastReasonCodeForCastStatusCode(error)
            // Handle error
        }

        override fun onSessionSuspended(session: CastSession, reason: Int) {}

        override fun onSessionResuming(session: CastSession, sessionId: String) {}

        override fun onSessionResumed(session: CastSession, wasSuspended: Boolean) {
            invalidateOptionsMenu()
        }

        override fun onSessionResumeFailed(session: CastSession, error: Int) {}

        override fun onSessionEnding(session: CastSession) {}

        override fun onSessionEnded(session: CastSession, error: Int) {
            finish()
        }
    }
    @OptIn(ExperimentalTime::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_player_loading)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)

        mCastContext = CastContext.getSharedInstance(this)
        mSessionManager = mCastContext.sessionManager

        mMediaRouteButton = findViewById<View>(R.id.media_route_button) as MediaRouteButton
        CastButtonFactory.setUpMediaRouteButton(applicationContext, mMediaRouteButton)

        mCastContext = CastContext.getSharedInstance(this)
        val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)
        this.accentColorHtml = sharedPreferences.getString("accent_color", "#ffffff")!!
        if (mCastContext.castState != CastState.NO_DEVICES_AVAILABLE) mMediaRouteButton.visibility =  View.VISIBLE

        mCastContext.addCastStateListener(CastStateListener { state ->
            if (state == CastState.NO_DEVICES_AVAILABLE) mMediaRouteButton.visibility = View.GONE else {
                if (mMediaRouteButton.visibility == View.GONE) mMediaRouteButton.visibility = View.VISIBLE
            }
        })
        if (supportActionBar != null) {
            supportActionBar!!.hide()
        }
        model.enclosure.observe(this, Observer<Enclosure?> { content ->
            if (content != null) {
                title = content.name
                initializePlayer(Uri.parse(content.url))
            }
        })
        model.playbackState.observe(this, Observer<PlaybackState?> { playbackState ->
            if (playbackState != null) {

                if (playbackState == PlaybackState.PLAYING) {
                    if (exoPauseButton != null) {
                        exoPauseButton!!.visibility = ImageButton.VISIBLE
                    }
                    if (exoPlayButton != null) {
                        exoPlayButton!!.visibility = ImageButton.GONE
                    }
                } else {
                    if (exoPauseButton != null) {
                        exoPauseButton!!.visibility = ImageButton.GONE
                    }
                    if (exoPlayButton != null) {
                        exoPlayButton!!.visibility = ImageButton.VISIBLE
                    }
                }
            }
        })
        model.position.observe(this, Observer<Float?> { pos ->
            if (pos != null) {
               if (youTubePlayerSeekBar != null) {
                   if (!isSeeking) {
                       youTubePlayerSeekBar!!.progress = pos.toInt()
                   }
               }
                if (positionTextView != null) {
                    var positionText = "-:--"
                    positionText = formatDuration(model.position.value!!.toLong())


                    var durationText = "-:--"
                    if (model.duration.value != null) {
                        durationText = formatDuration(model.duration.value!!.toLong())
                    }
                    positionTextView!!.text = getString(R.string.player_position_text, positionText, durationText)
                }
            }
        })
        model.duration.observe(this, Observer<Float?> { dur ->
            if (dur != null) {
                if (youTubePlayerSeekBar != null) {
                    if (!isSeeking) {
                        youTubePlayerSeekBar!!.max = dur.toInt()
                    }
                }
            }
        })
    }
    private fun initializePlayer(uri: Uri) {
        if (
            uri.toString().startsWith("https://youtu.be/") ||
            uri.toString().startsWith("https://www.youtube.com/watch")
        ) {
            initializeYouTubePlayer(uri)
        } else if (uri.toString().endsWith(".html")) {
            initializeHTML5Player(uri)
        } else {
            initializeM3u8Player(uri)
        }
    }
    @androidx.annotation.OptIn(UnstableApi::class) public override fun onStart() {
        super.onStart()
        if (Util.SDK_INT > 23) {
            val uri = intent?.data
            if (uri != null) {
                model.loadEnclosureByUri(uri, this)
            }
            if (playerView != null) {
                playerView!!.onResume()
            }
        }
    }

    @androidx.annotation.OptIn(UnstableApi::class) public override fun onResume() {
        super.onResume()
        mCastSession = mSessionManager.currentCastSession
        mSessionManager.addSessionManagerListener(mSessionManagerListener, CastSession::class.java)

        if (Util.SDK_INT <= 23 || player == null) {
            if (playerView != null) {
                playerView!!.onResume()
            }
        }
    }

    @androidx.annotation.OptIn(UnstableApi::class) public override fun onPause() {
        super.onPause()
        if (Util.SDK_INT <= 23) {
            if (playerView != null) {
                playerView!!.onPause()
            }
            releasePlayer()
        }
        mSessionManager.removeSessionManagerListener(mSessionManagerListener, CastSession::class.java)
        mCastSession = null
    }

    private fun releasePlayer() {
        if (player != null) {
            player!!.release()
            player = null
            mediaSource = null
        }
    }

    @androidx.annotation.OptIn(UnstableApi::class) public override fun onStop() {
        super.onStop()
        if (Util.SDK_INT > 23) {
            if (playerView != null) {
                playerView!!.onPause()
            }
            releasePlayer()
        }
    }

    public override fun onDestroy() {
        super.onDestroy()
    }
    @OptIn(DelicateCoroutinesApi::class)
    fun togglePlayerOverlay() {
        if (playerControlsLayout!!.visibility == LinearLayout.VISIBLE) {
            playerControlsLayout!!.animate().alpha(0.0f).setDuration(100).setListener(object: AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    super.onAnimationEnd(animation)
                    playerControlsLayout!!.visibility = LinearLayout.GONE
                }
            }).start()
            if (playerControlsVisibilityTimer != null && isOverlayTimerActive) {
                playerControlsVisibilityTimer!!.cancel()
                isOverlayTimerActive = false
            }
        } else {
            playerControlsLayout!!.visibility = LinearLayout.VISIBLE
            playerControlsLayout!!.animate().alpha(1.0f).setDuration(100).setListener(object: AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    super.onAnimationEnd(animation)
                }
            }).start()

            if (playerControlsVisibilityTimer != null && isOverlayTimerActive) {
                playerControlsVisibilityTimer!!.cancel()
                isOverlayTimerActive = false
            }
            playerControlsVisibilityTimer = Timer()
            playerControlsVisibilityTimer!!.schedule( object : TimerTask() {
                override fun run() {
                    GlobalScope.launch(Dispatchers.Main) {
                        playerControlsLayout!!.visibility = LinearLayout.GONE
                        isOverlayTimerActive = false
                    }
                }
            }, 5000)
            isOverlayTimerActive = true
        }
    }
    @SuppressLint("ClickableViewAccessibility")
    private fun initializeYouTubePlayer(uri: Uri) {
        setContentView(R.layout.activity_video_player_youtube)
        playerControlsLayout = findViewById(R.id.playerControlsLayout)
        youTubePlayerView = findViewById(R.id.youtube_player_view)
        //html5PlayerView = findViewById(R.id.html5_player_view)
        exoRewindButton = findViewById(R.id.exo_rew)
        exoForwardButton = findViewById(R.id.exo_ffwd)
        exoPauseButton = findViewById(androidx.media3.ui.R.id.exo_pause)
        exoPlayButton = findViewById(androidx.media3.ui.R.id.exo_play)
        youTubePlayerSeekBar = findViewById(R.id.youtube_player_seekbar)
        positionTextView = findViewById(R.id.positionTextView)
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
                if (model.enclosure.value!!.consumable != null) {
                    titleTextView!!.text = model.enclosure.value!!.consumable!!.name
                }
           //     titleTextView!!.text = model.enclosure.value!!.name
            }
        }
        if (subTitleTextView != null) {
            if (model.enclosure.value != null) {
                if (model.enclosure.value!!.consumable != null) {
                    if (model.enclosure.value!!.consumable!!.belongsTo != null) {
                        titleTextView!!.text = model.enclosure.value!!.consumable!!.belongsTo!!.name
                    }
                }
          //      subTitleTextView!!.text = model.enclosure.value!!.name
            }
        }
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
                val enclosure = model.enclosure.value!!
                if (enclosure.consumable != null) {
                    val consumable = enclosure.consumable!!

                    share.putExtra(Intent.EXTRA_SUBJECT, consumable.name)
                    share.putExtra(
                        Intent.EXTRA_TEXT,
                        "https://open.skyloft.nu/${consumable.type}/${consumable.slug}"
                    )
                    startActivity(Intent.createChooser(share, "Share link!"));
                }
            }
        }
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
        youTubePlayerSeekBar!!.progressDrawable.setTint(
            Color.parseColor(accentColorHtml)
        )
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
            val iFramePlayerOptions: IFramePlayerOptions = IFramePlayerOptions.Builder()
                .controls(0)
                .build()
            youTubePlayerView!!.initialize(
                object : AbstractYouTubePlayerListener() {
                    override fun onReady(@NonNull youTubePlayer: YouTubePlayer) {
                        this@VideoPlayerActivity.youTubePlayer = youTubePlayer
                        youTubePlayer.addListener(object: YouTubePlayerListener {
                            override fun onApiChange(youTubePlayer: YouTubePlayer) {
                            }

                            override fun onCurrentSecond(
                                youTubePlayer: YouTubePlayer,
                                second: Float
                            ) {
                                model.position.value = second
                            }

                            override fun onError(
                                youTubePlayer: YouTubePlayer,
                                error: PlayerConstants.PlayerError
                            ) {
                                TODO("Not yet implemented")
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
                        var videoId: String? = uri.getQueryParameter("v")
                        if (videoId == null) {
                            videoId = uri.pathSegments[uri.pathSegments.lastIndex]
                        }
                        if (videoId != null) {
                            youTubePlayer.loadVideo(videoId, 0f)
                        }

                    }
                },
                iFramePlayerOptions
            )
            lifecycle.addObserver(youTubePlayerView as YouTubePlayerView)

        }
    }

    @androidx.annotation.OptIn(UnstableApi::class) private fun initializeM3u8Player(uri: Uri) {
        setContentView(R.layout.activity_video_player_m3u8)
        playerControlsLayout = findViewById(R.id.playerControlsLayout)
        //youTubePlayerView = findViewById(R.id.youtube_player_view)
        //html5PlayerView = findViewById(R.id.html5_player_view)
        exoRewindButton = findViewById(R.id.exo_rew)
        exoForwardButton = findViewById(R.id.exo_ffwd)
        exoPauseButton = findViewById(androidx.media3.ui.R.id.exo_pause)
        exoPlayButton = findViewById(androidx.media3.ui.R.id.exo_play)
        youTubePlayerSeekBar = findViewById(R.id.youtube_player_seekbar)
        positionTextView = findViewById(R.id.positionTextView)
        titleTextView = findViewById(R.id.title)
        subTitleTextView = findViewById(R.id.sub_title)
        backButton = findViewById(R.id.back_button)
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
        exoPlayButton!!.setOnClickListener {
            if (playerView?.player != null) {
                playerView!!.player!!.play()
            }
        }
        exoPauseButton!!.setOnClickListener {
            if (playerView?.player != null) {
                playerView!!.player!!.pause()
            }
        }
        exoRewindButton!!.setOnClickListener {
            if (playerView?.player != null) {
                playerView!!.player!!.seekTo(model.position.value!!.minus(15f).toLong())
            }
        }
        exoForwardButton!!.setOnClickListener {
            if (playerView != null) {
                playerView!!.player!!.seekTo(model.position.value!!.plus(15f).toLong())
            }
        }
        if (playerView != null) {
            playerView!!.setOnClickListener { view ->
                togglePlayerOverlay()
                true
            }
        }
        view = findViewById(android.R.id.content)
        if (view != null) {
            view!!.setOnClickListener { view ->
                togglePlayerOverlay()
                true
            }
        }
        playerView = findViewById<View>(R.id.player_view) as PlayerView
        // Instantiate the player.
        player = ExoPlayer.Builder(this).build()
        // Attach player to the view.
        playerView!!.player = player
        // Prepare the player with the dash media source.
        val mediaItem = MediaItem.fromUri(
            uri
        )
        val dataSourceFactory: DataSource.Factory =
            DefaultDataSourceFactory(this, Util.getUserAgent(this, "Skyloft"), null)
        mediaSource = HlsMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem)
        player!!.prepare(mediaSource as MediaSource)
        player!!.playWhenReady = true
        player!!.addListener(object : Player.Listener {
            fun onMetadata(metadata: Metadata) {
            }

            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int
            ) {
                super.onPositionDiscontinuity(oldPosition, newPosition, reason)
                if (!isSeeking) {
                    model.position.value = player!!.currentPosition.toFloat()
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    model.playbackState.value = PlaybackState.PLAYING
                    model.duration.value = player!!.duration.toFloat()
                } else {
                    model.playbackState.value = PlaybackState.PAUSED
                }
            }
        })

        val movieMetadata = MediaMetadata(MediaMetadata.MEDIA_TYPE_MOVIE)
        movieMetadata.putString(MediaMetadata.KEY_TITLE, "Test Stream")
        movieMetadata.putString(MediaMetadata.KEY_ALBUM_ARTIST, "Test Artist")
        movieMetadata.addImage(WebImage(Uri.parse("https://github.com/mkaflowski/HybridMediaPlayer/blob/master/images/cover.jpg?raw=true")))
        val mediaInfo = MediaInfo.Builder(uri.toString())
            .setStreamType(MediaInfo.STREAM_TYPE_BUFFERED)
            .setContentType(MimeTypes.VIDEO_UNKNOWN)
            .setMetadata(movieMetadata).build()

        mCastPlayer = CastPlayer(CastContext.getSharedInstance(this))
        mCastPlayer!!.setSessionAvailabilityListener(object : SessionAvailabilityListener {
            override fun onCastSessionAvailable() {
                mCastPlayer!!.setMediaItem(mediaItem,0)
            }
            override fun onCastSessionUnavailable() {
                // Todo
            }
        })
    }

    private fun initializeHTML5Player(uri: Uri) {
        setContentView(R.layout.activity_video_player_youtube)
        playerControlsLayout = findViewById(R.id.playerControlsLayout)
        youTubePlayerView = findViewById(R.id.youtube_player_view)
        //html5PlayerView = findViewById(R.id.html5_player_view)
        exoRewindButton = findViewById(R.id.exo_rew)
        exoForwardButton = findViewById(R.id.exo_ffwd)
        exoPauseButton = findViewById(androidx.media3.ui.R.id.exo_pause)
        exoPlayButton = findViewById(androidx.media3.ui.R.id.exo_play)
        youTubePlayerSeekBar = findViewById(R.id.youtube_player_seekbar)
        positionTextView = findViewById(R.id.positionTextView)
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
}