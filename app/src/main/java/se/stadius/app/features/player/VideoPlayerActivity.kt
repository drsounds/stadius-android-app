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
import android.view.View
import android.widget.*
import android.widget.SeekBar.OnSeekBarChangeListener
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.Observer
import androidx.preference.PreferenceManager
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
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


class VideoPlayerActivity : AppCompatActivity() {
    private var backButton: ImageButton? = null
    private var videoPlayerFragment: VideoPlayerFragment? = null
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
    private var isOverlayTimerActive: Boolean = false
    private var isSeeking: Boolean = false
    private var positionTextView: TextView? = null
    private var titleTextView: TextView? = null
    private var subTitleTextView: TextView? = null
    private var shareButton: ImageButton? = null
    private var videoGlass: RelativeLayout? = null
    private var view: View? = null
    private var accentColorHtml: String = "#ffffff"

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
                initializePlayer(Uri.parse(content.url))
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
        positionTextView = findViewById(R.id.positionTextView)
        titleTextView = findViewById(R.id.title)
        subTitleTextView = findViewById(R.id.sub_title)
        backButton = findViewById(R.id.back_button)
        rotateButton = findViewById(R.id.rotate_button)
        shareButton = findViewById(R.id.share_button)
        view = findViewById(android.R.id.content)
        if (view != null) {
            view!!.setOnClickListener { view ->
                togglePlayerOverlay()
                true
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
        } else if (uri.toString().endsWith(".html")) {
            val html5PlayerFragment = HTML5PlayerFragment.newInstance(uri.toString())
            val ft = getSupportFragmentManager().beginTransaction()
            ft.replace(R.id.player_view, html5PlayerFragment).commit()
            videoPlayerFragment = html5PlayerFragment
        } else {
            val m3u8PlayerFragment = M3U8PlayerFragment.newInstance(uri.toString())

            val ft = getSupportFragmentManager().beginTransaction()
            ft.replace(R.id.player_view, m3u8PlayerFragment).commit()
            videoPlayerFragment = m3u8PlayerFragment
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
                true
            }
        }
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
            if (videoPlayerFragment != null) {
                videoPlayerFragment!!.onResume()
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

    public override fun onPause() {
        super.onPause()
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
        if (Util.SDK_INT > 23) {
            if (videoPlayerFragment != null) {
                videoPlayerFragment!!.onPause()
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

}