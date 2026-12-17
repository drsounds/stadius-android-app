package se.stadius.app.features.live

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.Toast
import androidx.lifecycle.Lifecycle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import se.stadius.app.BuildConfig
import se.stadius.app.R
import se.stadius.app.cast.Cast
import se.stadius.app.cast.CastChannelBinding
import se.stadius.app.cast.CastChannelHost
import java.text.DateFormat
import java.time.OffsetDateTime
import java.util.Date

/**
 * Watches one of Spacify's virtual live channels. The channel's own web player - its embed page,
 * https://app.spacify.se/play-channel/<key>/embed, which works the channel's schedule out with
 * JavaScript timers and plays what's on in a video element at the live edge - runs in a WebView
 * with `?controls=0`, so the page draws none of its own controls. Over it goes the same overlay as
 * the YouTube player in VideoPlayerActivity (back, titles, share, a tap shows and hides it), minus
 * what live TV has no use for: no ±15 s jumps, a stop button instead of pause, and no progress bar
 * or position and duration at the bottom.
 *
 * The page reports what's on through `SpacifyChannelHost.onState(json)` (this activity's
 * [Host]) and is driven through `window.spacifyChannel.play()`/`stop()` (spacify's
 * src/apps/content/components/ChannelEmbed.tsx). Stop drops the stream, as switching a TV off
 * would; play joins the broadcast again at the live edge. Leaving the app stops it too, and coming
 * back tunes in again unless the user had stopped it.
 */
class VirtualLiveActivity : AppCompatActivity() {
    companion object {
        private const val EXTRA_CHANNEL_KEY = "channel_key"
        private const val EXTRA_CHANNEL_NAME = "channel_name"
        private const val STATE_STOPPED = "stopped"
        private const val CONTROLS_TRANSITION_DURATION_MS = 320L
        private const val CONTROLS_HIDDEN_SCALE = 0.85f
        private const val CONTROLS_VISIBLE_MS = 5000L

        /** The channel's embeddable player, without its own controls. */
        fun embedUrl(channelKey: String): String =
            "https://${BuildConfig.SPACIFY_SITE_DOMAIN}/play-channel/${Uri.encode(channelKey)}/embed?controls=0"

        /** The channel's page, for sharing. */
        fun shareUrl(channelKey: String): String =
            "https://${BuildConfig.SPACIFY_SITE_DOMAIN}/play-channel/${Uri.encode(channelKey)}"

        fun open(context: Context, channelKey: String, channelName: String? = null) {
            context.startActivity(
                Intent(context, VirtualLiveActivity::class.java)
                    .putExtra(EXTRA_CHANNEL_KEY, channelKey)
                    .putExtra(EXTRA_CHANNEL_NAME, channelName)
            )
        }
    }

    private lateinit var channelKey: String
    private lateinit var webView: WebView
    private lateinit var playerControlsLayout: View
    private lateinit var topControlsLayout: View
    private lateinit var transportControlsLayout: View
    private lateinit var titleTextView: TextView
    private lateinit var subTitleTextView: TextView
    private lateinit var descriptionTextView: TextView
    private lateinit var liveBadge: View
    private lateinit var playButton: ImageButton
    private lateinit var stopButton: ImageButton

    private val handler = Handler(Looper.getMainLooper())
    private val hideControls = Runnable { hidePlayerOverlay() }
    private val clock = DateFormat.getTimeInstance(DateFormat.SHORT)

    /** Stopped by the user (kept across recreation and backgrounding). */
    private var stoppedByUser = false
    private var channelName: String? = null

    // Casting the channel to a Chromecast (Space Play only): the TV gets the channel's schedule as
    // a queue (see SpacePlayCast.bindChannel) and the WebView stays stopped meanwhile.
    private var castBinding: CastChannelBinding? = null
    /** "Casting to <TV>" while casting, shown instead of what's on. */
    private var castingStatus: String? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        channelKey = intent.getStringExtra(EXTRA_CHANNEL_KEY) ?: run {
            finish()
            return
        }
        channelName = intent.getStringExtra(EXTRA_CHANNEL_NAME)
        stoppedByUser = savedInstanceState?.getBoolean(STATE_STOPPED) ?: false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        supportActionBar?.hide()
        setContentView(R.layout.activity_virtual_live)

        webView = findViewById(R.id.live_web_view)
        playerControlsLayout = findViewById(R.id.playerControlsLayout)
        topControlsLayout = findViewById(R.id.topControlsLayout)
        transportControlsLayout = findViewById(R.id.transportControlsLayout)
        titleTextView = findViewById(R.id.title)
        subTitleTextView = findViewById(R.id.sub_title)
        descriptionTextView = findViewById(R.id.descriptionTextView)
        liveBadge = findViewById(R.id.live_badge)
        playButton = findViewById(R.id.live_play)
        stopButton = findViewById(R.id.live_stop)

        applySystemBarInsetsPadding(playerControlsLayout)
        titleTextView.text = channelName.orEmpty()
        findViewById<View>(R.id.back_button).setOnClickListener { finish() }
        findViewById<View>(R.id.share_button).setOnClickListener { share() }
        playButton.setOnClickListener {
            stoppedByUser = false
            play()
            showPlayerOverlay()
        }
        stopButton.setOnClickListener {
            stoppedByUser = true
            stop()
            showPlayerOverlay()
        }
        listOf<View>(findViewById(R.id.video_glass), playerControlsLayout).forEach {
            it.setOnClickListener { togglePlayerOverlay() }
        }
        updateButtons(playing = !stoppedByUser)

        webView.setBackgroundColor(android.graphics.Color.BLACK)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            // The page starts the broadcast on its own, with sound.
            mediaPlaybackRequiresUserGesture = false
        }
        webView.addJavascriptInterface(Host(), "SpacifyChannelHost")
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            // Only the player stays in here; anything it links to opens in the browser.
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                if (request.url.host == BuildConfig.SPACIFY_SITE_DOMAIN && request.url.path?.endsWith("/embed") == true) return false
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, request.url))
                } catch (e: Exception) {
                    // Nothing to open it with.
                }
                return true
            }

            override fun onPageFinished(view: WebView, url: String) {
                if (stoppedByUser || castingStatus != null) stop()
            }

            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (request.isForMainFrame) {
                    subTitleTextView.text = getString(R.string.live_channels_failed)
                    subTitleTextView.visibility = View.VISIBLE
                    showPlayerOverlay(autoHide = false)
                }
            }
        }
        Cast.controller(this)?.let { cast ->
            cast.addCastButton(findViewById<ViewGroup>(R.id.cast_button_container))
            castBinding = cast.bindChannel(this, castHost)
        }
        if (savedInstanceState == null || webView.restoreState(savedInstanceState) == null) {
            webView.loadUrl(embedUrl(channelKey))
        }
        showPlayerOverlay()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_STOPPED, stoppedByUser)
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
        ViewCompat.requestApplyInsets(playerControlsLayout)
        // Back from the background: tune in again at the live edge (unless the TV has it).
        if (!stoppedByUser && castingStatus == null) play()
    }

    override fun onPause() {
        // Live TV doesn't wait: leaving stops the broadcast rather than pausing it.
        stop()
        webView.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        castBinding?.release()
        castBinding = null
        handler.removeCallbacksAndMessages(null)
        if (::webView.isInitialized) {
            webView.removeJavascriptInterface("SpacifyChannelHost")
            webView.destroy()
        }
        super.onDestroy()
    }

    private fun play() {
        webView.evaluateJavascript("window.spacifyChannel && window.spacifyChannel.play()", null)
        updateButtons(playing = true)
    }

    private fun stop() {
        webView.evaluateJavascript("window.spacifyChannel && window.spacifyChannel.stop()", null)
        updateButtons(playing = false)
    }

    private fun updateButtons(playing: Boolean) {
        // While the TV has the channel, the Cast button and its controllers are the controls.
        val casting = castingStatus != null
        stopButton.visibility = if (playing && !casting) View.VISIBLE else View.GONE
        playButton.visibility = if (playing || casting) View.GONE else View.VISIBLE
    }

    private val castHost = object : CastChannelHost {
        override val channelKey: String get() = this@VirtualLiveActivity.channelKey

        override fun onCastStarted(status: String) {
            castingStatus = status
            stop()
            subTitleTextView.text = status
            subTitleTextView.visibility = View.VISIBLE
            liveBadge.visibility = View.GONE
            updateButtons(playing = false)
            showPlayerOverlay()
        }

        override fun onCastEnded() {
            castingStatus = null
            if (!stoppedByUser && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) play()
            else updateButtons(playing = false)
            showPlayerOverlay()
        }

        override fun onCastRefused(message: String) {
            Toast.makeText(this@VirtualLiveActivity, message, Toast.LENGTH_LONG).show()
        }
    }

    private fun share() {
        val share = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT)
            .putExtra(Intent.EXTRA_SUBJECT, channelName ?: titleTextView.text.toString())
            .putExtra(Intent.EXTRA_TEXT, shareUrl(channelKey))
        startActivity(Intent.createChooser(share, getString(R.string.share)))
    }

    /**
     * What the page reports (ChannelEmbedState in spacify's ChannelEmbed.tsx). Until the channel has
     * loaded, `channel`, `airing` and `next` are JSON nulls, so every field is read null-safely: Gson's
     * getAsJsonObject() and asString/asBoolean throw on a JsonNull, which crashed the player on start.
     */
    private fun applyState(state: JsonObject) {
        val channel = state.obj("channel")
        val airing = state.obj("airing")
        val next = state.obj("next")
        val stopped = state.bool("stopped")
        channel?.str("name")?.let {
            channelName = it
            titleTextView.text = it
        }
        if (state.bool("notFound")) {
            subTitleTextView.text = getString(R.string.live_channels_failed)
            subTitleTextView.visibility = View.VISIBLE
            liveBadge.visibility = View.GONE
            return
        }
        val airingTitle = airing?.str("title")
        val show = airing?.str("show")?.takeIf { it != airingTitle }
        subTitleTextView.text = when {
            castingStatus != null -> castingStatus
            stopped -> getString(R.string.live_stopped)
            // Between broadcasts the page shows the channel's "up next" screen.
            airingTitle == null && next != null -> getString(R.string.live_break)
            airingTitle == null -> getString(R.string.live_off_air)
            show != null -> "$show · $airingTitle"
            else -> airingTitle
        }
        subTitleTextView.visibility = View.VISIBLE
        liveBadge.visibility = if (airing != null && !stopped && castingStatus == null) View.VISIBLE else View.GONE
        val nextTitle = next?.str("title")
        val nextAt = next?.str("startsAt")?.let { parseTime(it) }
        if (nextTitle != null && nextAt != null) {
            descriptionTextView.text = getString(R.string.live_next, clock.format(nextAt), nextTitle)
            descriptionTextView.visibility = View.VISIBLE
        } else {
            descriptionTextView.visibility = View.GONE
        }
        if (stopped || !stoppedByUser) updateButtons(playing = !stopped)
    }

    private fun JsonObject.obj(key: String): JsonObject? =
        get(key)?.takeIf { it.isJsonObject }?.asJsonObject

    private fun JsonObject.str(key: String): String? =
        get(key)?.takeIf { it.isJsonPrimitive }?.asString

    private fun JsonObject.bool(key: String): Boolean =
        get(key)?.takeIf { it.isJsonPrimitive }?.asJsonPrimitive?.takeIf { it.isBoolean }?.asBoolean == true

    private fun parseTime(iso: String): Date? =
        try {
            Date(OffsetDateTime.parse(iso).toInstant().toEpochMilli())
        } catch (e: Exception) {
            null
        }

    /** The page's side of the bridge: called on a WebView thread. */
    private inner class Host {
        @JavascriptInterface
        fun onState(json: String) {
            val state = try {
                JsonParser.parseString(json).asJsonObject
            } catch (e: Exception) {
                return
            }
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                try {
                    applyState(state)
                } catch (e: RuntimeException) {
                    // A state this build doesn't understand mustn't take the player down.
                    Log.w("VirtualLive", "Couldn't apply the channel's state", e)
                }
            }
        }
    }

    // ---- The overlay (as in VideoPlayerActivity) ------------------------------------------

    // The overlay is full-bleed under edge-to-edge: pad it clear of the system bars on all sides.
    private fun applySystemBarInsetsPadding(view: View) {
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        ViewCompat.requestApplyInsets(view)
    }

    private fun togglePlayerOverlay() {
        if (playerControlsLayout.visibility == View.VISIBLE) hidePlayerOverlay() else showPlayerOverlay()
    }

    private fun showPlayerOverlay(autoHide: Boolean = true) {
        playerControlsLayout.animate().cancel()
        topControlsLayout.animate().cancel()
        transportControlsLayout.animate().cancel()
        playerControlsLayout.visibility = View.VISIBLE
        topControlsLayout.translationY = -topControlsLayout.height.toFloat()
        listOf(topControlsLayout, transportControlsLayout).forEach {
            it.scaleX = CONTROLS_HIDDEN_SCALE
            it.scaleY = CONTROLS_HIDDEN_SCALE
        }
        playerControlsLayout.animate().alpha(1f).setDuration(CONTROLS_TRANSITION_DURATION_MS).setListener(null).start()
        topControlsLayout.animate().translationY(0f).scaleX(1f).scaleY(1f).setDuration(CONTROLS_TRANSITION_DURATION_MS).start()
        transportControlsLayout.animate().scaleX(1f).scaleY(1f).setDuration(CONTROLS_TRANSITION_DURATION_MS).start()
        handler.removeCallbacks(hideControls)
        // Stopped or off: keep the controls up so play is right there.
        if (autoHide && stopButton.visibility == View.VISIBLE) handler.postDelayed(hideControls, CONTROLS_VISIBLE_MS)
    }

    private fun hidePlayerOverlay() {
        handler.removeCallbacks(hideControls)
        playerControlsLayout.animate().cancel()
        topControlsLayout.animate().cancel()
        transportControlsLayout.animate().cancel()
        playerControlsLayout.animate().alpha(0f).setDuration(CONTROLS_TRANSITION_DURATION_MS)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    playerControlsLayout.visibility = View.GONE
                }
            }).start()
        topControlsLayout.animate().translationY(-topControlsLayout.height.toFloat())
            .scaleX(CONTROLS_HIDDEN_SCALE).scaleY(CONTROLS_HIDDEN_SCALE)
            .setDuration(CONTROLS_TRANSITION_DURATION_MS).start()
        transportControlsLayout.animate().scaleX(CONTROLS_HIDDEN_SCALE).scaleY(CONTROLS_HIDDEN_SCALE)
            .setDuration(CONTROLS_TRANSITION_DURATION_MS).start()
    }
}
