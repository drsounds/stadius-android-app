package se.stadius.app.features.player

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.PersistableBundle
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.View.OnTouchListener
import android.widget.*
import android.widget.SeekBar.OnSeekBarChangeListener
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.lifecycle.Observer
import androidx.preference.PreferenceManager
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.Target
import com.github.rubensousa.previewseekbar.PreviewBar
import com.github.rubensousa.previewseekbar.PreviewLoader
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.hls.HlsMediaSource
import com.google.android.exoplayer2.ui.DefaultTimeBar
import com.google.android.exoplayer2.ui.PlayerView
import com.google.android.exoplayer2.ui.StyledPlayerView
import com.google.android.exoplayer2.upstream.DataSource
import com.google.android.exoplayer2.upstream.DefaultBandwidthMeter
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory
import com.google.android.exoplayer2.util.Util
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.R
import se.stadius.app.models.Enclosure
import se.stadius.app.utils.formatDuration
import java.util.*
import kotlin.time.ExperimentalTime

class VideoPlayerActivity : AppCompatActivity(), PreviewLoader, PreviewBar.OnScrubListener  {
    private var playerLayout: LinearLayout? = null
    private var playerFooter: LinearLayout? = null
    private var player: ExoPlayer? = null
    private var backButton: ImageButton? = null
    private var videoPlayerFragment: VideoPlayerFragment? = null
    private var playerView: PlayerView? = null
    private var model: VideoPlayerViewModel = VideoPlayerViewModel()
    private var rotateButton: ImageButton? = null
    private var playerControlsLayout: LinearLayout? = null
    private var playerControlsVisibilityTimer: Timer? = null
    private var exoRewindButton: ImageButton? = null
    private var exoForwardButton: ImageButton? = null
    private var exoPlayButton: ImageButton? = null
    private var controls: LinearLayout? = null
    private var exoPauseButton: ImageButton? = null
    private var playerSeekBar: SeekBar? = null
    private var defaultTimeBar: DefaultTimeBar? = null
    private var isOverlayTimerActive: Boolean = false
    private var isSeeking: Boolean = false
    private var positionTextView: TextView? = null
    private var titleTextView: TextView? = null
    private var subTitleTextView: TextView? = null
    private var shareButton: ImageButton? = null
    private var videoGlass: RelativeLayout? = null
    private var view: View? = null
    private var accentColorHtml: String = "#ffffff"
    private var imageView: ImageView? = null;
    private var m3u8PlayerFragment: M3U8PlayerFragment? = null
    private var resumeVideoOnPreviewStop : Boolean = false;

    @OptIn(ExperimentalTime::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_player_loading)
        val sharedPrefs = PreferenceManager.getDefaultSharedPreferences(this)
        val orientation = sharedPrefs.getString("player.orientation", "portrait")
        if (orientation == "landscape") {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
        if (orientation == "portrait") {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        controls = findViewById(R.id.controls)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)
        this.accentColorHtml = sharedPreferences.getString("accent_color", "#ffffff")!!

        if (supportActionBar != null) {
            supportActionBar!!.hide()
        }
        model.enclosure.observe(this, Observer<Enclosure?> { content ->
            if (content != null) {
                title = content.name
                if (
                    content.url.startsWith("https://youtu.be/") ||
                    content.url.startsWith("https://www.youtube.com/watch")
                ) {
                    initializePlayer(Uri.parse(content.url))
                } else {
                    initializeM3u8Player(Uri.parse(content.url))
                }
            }
        })
        if (exoRewindButton != null) {
            exoRewindButton!!.visibility = ImageButton.GONE
        }
        if (exoForwardButton != null) {
            exoForwardButton!!.visibility = ImageButton.GONE
        }
        if (exoPauseButton != null) {
            exoPauseButton!!.visibility = ImageButton.GONE
        }
        if (exoPlayButton != null) {
            exoPlayButton!!.visibility = ImageButton.GONE
        }
        model.playbackState.observe(this, Observer<PlaybackState?> { playbackState ->
            if (playbackState != null) {

                if (exoRewindButton != null) {
                    exoRewindButton!!.visibility = ImageButton.VISIBLE
                }
                if (exoForwardButton != null) {
                    exoForwardButton!!.visibility = ImageButton.VISIBLE
                }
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
                if (playerSeekBar != null) {
                   if (!isSeeking) {
                        playerSeekBar!!.progress = pos.toInt()
                   }
                }
                if (defaultTimeBar != null) {
                    if (!isSeeking) {
                      //  defaultTimeBar!!.progress = pos.toInt()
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
                if (playerSeekBar != null) {
                    if (!isSeeking) {
                        playerSeekBar!!.max = dur.toInt()
                    }
                }
            }
        })
    }
    private fun setPortrait() {
        val sharedPref = PreferenceManager.getDefaultSharedPreferences(this)
        val editor = sharedPref.edit()

        editor.putString("player.orientation", "portrait")
        editor.apply()
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }
    private fun setLandscape() {
        val sharedPref = PreferenceManager.getDefaultSharedPreferences(this)
        val editor = sharedPref.edit()

        editor.putString("player.orientation", "landscape")
        editor.apply()
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
    }
    var intermediateProgress : Int = 0
    private fun initializePlayer(uri: Uri) {
        setContentView(R.layout.activity_video_player)
        playerControlsLayout = findViewById(R.id.playerControlsLayout)
        exoRewindButton = findViewById(com.google.android.exoplayer2.R.id.exo_rew)
        exoForwardButton = findViewById(com.google.android.exoplayer2.R.id.exo_ffwd)
        exoPauseButton = findViewById(com.google.android.exoplayer2.R.id.exo_pause)
        exoPlayButton = findViewById(com.google.android.exoplayer2.R.id.exo_play)
        playerSeekBar = findViewById(R.id.player_seekbar)
        defaultTimeBar = findViewById(R.id.exo_progress)
        positionTextView = findViewById(R.id.positionTextView)
        titleTextView = findViewById(R.id.title)
        subTitleTextView = findViewById(R.id.sub_title)
        backButton = findViewById(R.id.back_button)
        rotateButton = findViewById(R.id.rotate_button)
        shareButton = findViewById(R.id.share_button)
        view = findViewById(android.R.id.content)
        playerFooter = findViewById(R.id.player_footer)
        if (view != null) {
            view!!.setOnClickListener { view ->
                togglePlayerOverlay()
            }
        }


        if (backButton != null) {
            backButton!!.setOnClickListener {
                finish()
            }
        }
        if (rotateButton != null) {
            rotateButton!!.setOnClickListener {
                if (requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) {
                    setPortrait()
                } else {
                    setLandscape()
                }
            }
        }
        if (titleTextView != null) {
            if (model.enclosure.value != null) {
                titleTextView!!.text = model.enclosure.value!!.name
            }
        }

        playerSeekBar!!.progressTintList = ColorStateList.valueOf(
            Color.parseColor(accentColorHtml)
        )

        defaultTimeBar!!.setPlayedColor(
            Color.parseColor(accentColorHtml)
        )

        playerSeekBar!!.secondaryProgressTintList = ColorStateList.valueOf(
            Color.parseColor("#888888")
        )
        playerSeekBar!!.setOnSeekBarChangeListener(object : OnSeekBarChangeListener {
            override fun onProgressChanged(p0: SeekBar?, p1: Int, p2: Boolean) {
                intermediateProgress = p1
            }

            override fun onStartTrackingTouch(p0: SeekBar?) {
                isSeeking = true
            }

            override fun onStopTrackingTouch(p0: SeekBar?) {
                isSeeking = false
                videoPlayerFragment!!.seekTo(intermediateProgress.toLong())
            }

        })
        if (subTitleTextView != null) {
            if (model.enclosure.value != null) {
                subTitleTextView!!.text = model.enclosure.value!!.name
            }
        }
        exoPlayButton!!.setOnClickListener {
            if (videoPlayerFragment != null) {
                videoPlayerFragment!!.play()
            }
        }
        exoPauseButton!!.setOnClickListener {
            if (videoPlayerFragment != null) {
                videoPlayerFragment!!.pause()
            }
        }
        exoRewindButton!!.setOnClickListener {
            if (videoPlayerFragment != null) {
                videoPlayerFragment!!.seekTo(model.position.value!!.minus(15f).toLong())
            }
        }
        exoForwardButton!!.setOnClickListener {
            if (videoPlayerFragment != null) {
                videoPlayerFragment!!.seekTo(model.position.value!!.plus(15f).toLong())
            }
        }

        exoPlayButton!!.setOnClickListener {
            if (videoPlayerFragment != null) {
                videoPlayerFragment!!.play()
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
        // Prepare the player with the dash media source.

        if (
            uri.toString().startsWith("https://youtu.be/") ||
            uri.toString().startsWith("https://www.youtube.com/watch")
        ) {
            val youTubeVideoPlayerFragment = YouTubePlayerFragment.newInstance(uri.toString())
            val ft = getSupportFragmentManager().beginTransaction()
            ft.replace(R.id.player_view, youTubeVideoPlayerFragment).commit()
            videoPlayerFragment = youTubeVideoPlayerFragment
            playerSeekBar!!.visibility = SeekBar.VISIBLE
            defaultTimeBar!!.visibility = DefaultTimeBar.GONE
        } else if (uri.toString().endsWith(".html")) {
            val html5PlayerFragment = HTML5PlayerFragment.newInstance(uri.toString())
            val ft = getSupportFragmentManager().beginTransaction()
            ft.replace(R.id.player_view, html5PlayerFragment).commit()
            videoPlayerFragment = html5PlayerFragment
            playerSeekBar!!.visibility = SeekBar.VISIBLE
            defaultTimeBar!!.visibility = DefaultTimeBar.GONE

        }
        model.isLoading.observe(this, {
            isLoading ->
            if (controls != null) {
                if (isLoading) {
                    controls!!.visibility = LinearLayout.INVISIBLE
                } else {
                    controls!!.visibility = LinearLayout.VISIBLE
                }
            }
        })
        videoPlayerFragment!!.addListener(object: PlayerFragmentEventListener {
            override fun onLoadingChanged(isLoading: Boolean) {
                this@VideoPlayerActivity.runOnUiThread {
                    model.isLoading.value = isLoading
                }
            }
            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int
            ) {
                if (!isSeeking) {
                    model.position.value = newPosition.positionMs.toFloat()
                }
            }

            override fun onClick(view: View) {
                Log.v("Player", "Click")
                togglePlayerOverlay()
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    model.playbackState.value = PlaybackState.PLAYING
                } else {
                    model.playbackState.value = PlaybackState.PAUSED
                }
            }

            override fun onCurrentSecond(pos: Float) {
                this@VideoPlayerActivity.runOnUiThread {
                    model.position.value = pos
                }
            }

            override fun onStateChange(state: PlaybackState) {
                this@VideoPlayerActivity.runOnUiThread {
                    model.playbackState.value = state
                }
            }

            override fun onPlayerLoaded() {
            }


            override fun onPositionChanged(position: Float) {
                this@VideoPlayerActivity.runOnUiThread {
                    model.position.value = position
                }
            }

            override fun onDurationChange(duration: Float) {
                this@VideoPlayerActivity.runOnUiThread {
                    model.duration.value = duration
                }
            }
        })
        if (videoGlass != null) {
            videoGlass!!.setOnClickListener { view ->
                togglePlayerOverlay()
            }
        }
    }

    private var timer: Timer? = null
    private var mediaSource: MediaSource? = null
    private var firstLoaded: Boolean = false

    private fun initializeM3u8Player(uri: Uri) {
        setContentView(R.layout.activity_video_player_m3u8)
        playerView = findViewById(R.id.player_view)
        playerLayout = playerView!!.findViewById(R.id.playerControlsLayout)
        playerControlsLayout = playerView!!.findViewById(R.id.playerControlsLayout)
        defaultTimeBar = playerView!!.findViewById(com.google.android.exoplayer2.R.id.exo_progress)
        positionTextView = playerView!!.findViewById(R.id.positionTextView)
        titleTextView = playerView!!.findViewById(R.id.title)
        subTitleTextView = playerView!!.findViewById(R.id.sub_title)
        backButton = playerView!!.findViewById(R.id.back_button)
        rotateButton = playerView!!.findViewById(R.id.rotate_button)
        shareButton = playerView!!.findViewById(R.id.share_button)
        view = playerView
        playerLayout!!.setOnClickListener {
            if (playerView!!.player!!.isPlaying) {
                playerView!!.hideController()
            }
        }
        playerView!!.setControllerVisibilityListener {
            visibility ->

            if (playerLayout!!.tag != "IN_ANIMATION") {
                if (playerLayout != null && playerFooter != null) {
                    if (visibility == View.GONE) {
                        playerLayout!!.tag = "IN_ANIMATION"
                        playerLayout!!.animate().alpha(0f).setDuration(450L).withEndAction {
                            playerView!!.hideController(); playerLayout!!.tag = ""
                        }.start()
                        playerFooter!!.animate().translationY(0f).setDuration(450L).start()
                    } else if (visibility == View.VISIBLE){
                        playerLayout!!.animate().alpha(0f).setDuration(450L).start()
                        playerFooter!!.animate().translationY(20f).setDuration(450L).start()
                    }
                }
            }
        }
        playerLayout!!.setOnTouchListener(object: OnTouchListener {
            override fun onTouch(p0: View?, p1: MotionEvent?): Boolean {

                if (playerView!!.player!!.isPlaying) {
                    playerView!!.hideController()
                }
                return true
            }

        })

        val mediaItem = MediaItem.fromUri(
            Uri.parse(uri.toString())
        )
        var band_width_meter = DefaultBandwidthMeter()
        val dataSourceFactory: DataSource.Factory =
            DefaultDataSourceFactory(this, Util.getUserAgent(this, "Skyloft"), band_width_meter)
        mediaSource = HlsMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem)
        player = ExoPlayer.Builder(this).build().also {
            exoPlayer ->
            val mediaItem = MediaItem.fromUri(uri)
            exoPlayer.setMediaItem(mediaItem)
        }
        playerView!!.player = player
        playerView!!.player!!.playWhenReady = true
        playerView!!.useController = true
        playerView!!.controllerAutoShow = true

        player!!.prepare()

        if (backButton != null) {
            backButton!!.setOnClickListener {
                finish()
            }
        }
        if (rotateButton != null) {
            rotateButton!!.setOnClickListener {
                if (requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) {
                    setPortrait()
                } else {
                    setLandscape()
                }
            }
        }
        if (titleTextView != null) {
            if (model.enclosure.value != null) {
                titleTextView!!.text = model.enclosure.value!!.name
            }
        }

        defaultTimeBar!!.setPlayedColor(
            Color.parseColor(accentColorHtml)
        )

        timer = Timer()
        timer!!.schedule(
            object : TimerTask() {
                override fun run() {
                    this@VideoPlayerActivity.runOnUiThread {
                        if (!firstLoaded) {
                            loadPosition()
                            firstLoaded = true
                        }
                    }
                }
            },
            100
        )
        timer!!.scheduleAtFixedRate(
            object : TimerTask() {
                override fun run() {
                    this@VideoPlayerActivity.runOnUiThread {
                        model.position.value = playerView!!.player!!.currentPosition.toFloat()
                        savePosition()
                    }
                }
            },
            100,
            100
        )

        if (subTitleTextView != null) {
            if (model.enclosure.value != null) {
                subTitleTextView!!.text = model.enclosure.value!!.name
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
        // Prepare the player with the dash media source.

        model.isLoading.observe(this, {
                isLoading ->
            if (controls != null) {
                if (isLoading) {
                    controls!!.visibility = LinearLayout.INVISIBLE
                } else {

                    controls!!.visibility = LinearLayout.VISIBLE
                }
            }
        })
        model.enclosure.observe(this) { value ->
            if (value != null) {
                titleTextView!!.text = value.name
                subTitleTextView!!.text = value.type
            }
        }
        playerView!!.player!!.addListener(object: Player.Listener {

            override fun onIsLoadingChanged(isLoading: Boolean) {
                super.onIsLoadingChanged(isLoading)
                model.isLoading.value = isLoading
                model.duration.value = playerView!!.player!!.duration.toFloat()

            }

        })
    }

    override fun onCreate(savedInstanceState: Bundle?, persistentState: PersistableBundle?) {
        super.onCreate(savedInstanceState, persistentState)
    }

    public override fun onStart() {
        super.onStart()
        if (Util.SDK_INT > 23) {
            val uri = intent?.data
            if (uri != null) {
                model.loadEnclosureByUri(uri, this)
            }
        }
    }

    public override fun onResume() {
        super.onResume()
        if (Util.SDK_INT <= 23) {
            if (videoPlayerFragment != null) {
                videoPlayerFragment!!.onResume()
            }
        }
    }
    private fun loadFloat(attrName: String, defaultValue: Float) : Float {
        val sharedPref = PreferenceManager.getDefaultSharedPreferences(
            this
        )
        return sharedPref.getFloat(attrName, defaultValue)
    }
    private  fun saveFloat(attrName: String, value: Float) {
        if (player != null) {
            val sharedPref = PreferenceManager.getDefaultSharedPreferences(

                this
            )
            val editor = sharedPref.edit()
            val uri = Uri.parse(model.enclosure.value!!.url)

            editor.putFloat("$uri#p$attrName", value)
            editor.apply()
        }
    }
    private fun loadPosition() {
        val position = loadFloat("position", 0f)
        if (player != null) {
            player!!.seekTo(position.toLong())
        }
    }
    private fun savePosition() {
        if (player != null) {
            saveFloat("position", player!!.currentPosition.toFloat())
        }
    }
    public override fun onPause() {
        super.onPause()
        savePosition()

        if (playerView != null) {
            if (playerView!!.player != null) {
                playerView!!.player!!.pause()
            }
        }
        if (Util.SDK_INT <= 23) {
            if (videoPlayerFragment != null) {
                videoPlayerFragment!!.onPause()
            }
            releasePlayer()
        }
    }

    private fun releasePlayer() {
        if (videoPlayerFragment != null) {
            videoPlayerFragment!!.release()
        }
    }

    public override fun onStop() {
        super.onStop()
        savePosition()
        if (playerView != null) {
            if (playerView!!.player != null) {
                playerView!!.player!!.stop()
            }
        }
        if (Util.SDK_INT > 23) {
            if (videoPlayerFragment != null) {
                videoPlayerFragment!!.onPause()
            }
            releasePlayer()
        }
    }

    public override fun onDestroy() {
        savePosition()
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

    override fun loadPreview(currentPosition: Long, max: Long) {
        /*
        Glide.with(imageView!!)
            .load(R.raw.thumbnail_sprite)
            .override(Target.SIZE_ORIGINAL, Target.SIZE_ORIGINAL)
            .transform(GlideThumbnailTransformation(currentPosition))
            .into(imageView);
            */
    }

    override fun onScrubStart(previewBar: PreviewBar?) {
    }

    override fun onScrubMove(previewBar: PreviewBar?, progress: Int, fromUser: Boolean) {

    }

    override fun onScrubStop(previewBar: PreviewBar?) {
    }

}