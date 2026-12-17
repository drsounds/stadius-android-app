package se.stadius.app.tv

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.util.Log
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import se.stadius.app.BuildConfig
import se.stadius.app.R
import se.stadius.app.features.live.LiveChannel
import se.stadius.app.features.live.VirtualLiveActivity
import java.text.DateFormat
import java.time.OffsetDateTime
import java.util.Date

/**
 * Watches Spacify's virtual live channels on the TV, the way a TV set does: the channel fills the
 * screen, an info bar (channel, what's on, what's next) comes up when tuning in and on any key,
 * up/down and the remote's channel keys zap to the previous/next channel, OK or play/pause stops
 * and resumes the broadcast, and Back leaves.
 *
 * The picture is the channel's own web player, as in the phone app's VirtualLiveActivity
 * ([VirtualLiveActivity.embedUrl], `?controls=0`), driven over the same bridge:
 * `SpacifyChannelHost.onState(json)` from the page, `window.spacifyChannel.play()/stop()` to it.
 * The WebView never takes focus, so every key comes here.
 */
class TvLiveActivity : ComponentActivity() {
    companion object {
        private const val EXTRA_KEYS = "channel_keys"
        private const val EXTRA_NAMES = "channel_names"
        private const val EXTRA_INDEX = "channel_index"
        private const val STATE_INDEX = "index"
        private const val STATE_STOPPED = "stopped"
        private const val INFO_VISIBLE_MS = 5000L

        /** Tunes in to [channels][index]; the others are a key press away. */
        fun open(context: Context, channels: List<LiveChannel>, index: Int) {
            context.startActivity(
                Intent(context, TvLiveActivity::class.java)
                    .putExtra(EXTRA_KEYS, channels.map { it.key }.toTypedArray())
                    .putExtra(EXTRA_NAMES, channels.map { it.name }.toTypedArray())
                    .putExtra(EXTRA_INDEX, index)
            )
        }

        /** Tunes in to one channel cast from a phone (se.stadius.app.tv.cast.TvCastReceiver). */
        fun openCast(context: Context, channelKey: String, channelName: String?) {
            context.startActivity(
                Intent(context, TvLiveActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    .putExtra(EXTRA_KEYS, arrayOf(channelKey))
                    .putExtra(EXTRA_NAMES, arrayOf(channelName.orEmpty()))
                    .putExtra(EXTRA_INDEX, 0)
            )
        }
    }

    private lateinit var keys: Array<String>
    private lateinit var names: Array<String>
    private var index = 0
    private var stoppedByUser = false

    private lateinit var webView: WebView
    private lateinit var info: View
    private lateinit var channelView: TextView
    private lateinit var nowView: TextView
    private lateinit var nextView: TextView
    private val handler = Handler(Looper.getMainLooper())
    private val hideInfo = Runnable { info.animate().alpha(0f).setDuration(300).start() }
    private val clock = DateFormat.getTimeInstance(DateFormat.SHORT)

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        keys = intent.getStringArrayExtra(EXTRA_KEYS)?.takeIf { it.isNotEmpty() } ?: run {
            finish()
            return
        }
        names = intent.getStringArrayExtra(EXTRA_NAMES) ?: Array(keys.size) { "" }
        index = (savedInstanceState?.getInt(STATE_INDEX) ?: intent.getIntExtra(EXTRA_INDEX, 0)).coerceIn(0, keys.size - 1)
        stoppedByUser = savedInstanceState?.getBoolean(STATE_STOPPED) ?: false

        webView = WebView(this).apply {
            setBackgroundColor(Color.BLACK)
            isFocusable = false
            isFocusableInTouchMode = false
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            // The page starts the broadcast on its own, with sound.
            settings.mediaPlaybackRequiresUserGesture = false
            addJavascriptInterface(Host(), "SpacifyChannelHost")
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                // Only the channel's player stays in here; nothing else opens on the TV.
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
                    !(request.url.host == BuildConfig.SPACIFY_SITE_DOMAIN && request.url.path?.endsWith("/embed") == true)

                override fun onPageFinished(view: WebView, url: String) {
                    if (stoppedByUser) stop()
                }
            }
        }
        setContentView(FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            addView(webView, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
            addView(buildInfoBar(), FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM))
        })
        tune()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    /** The info bar at the bottom: channel, now, next and the keys. */
    private fun buildInfoBar(): View {
        fun text(sizeSp: Float, color: Int) = TextView(this).apply {
            setTextColor(color)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
            maxLines = 1
        }
        channelView = text(30f, Color.WHITE)
        nowView = text(20f, Color.WHITE)
        nextView = text(16f, Color.parseColor("#BBBBBB"))
        val hint = text(14f, Color.parseColor("#999999")).apply { setText(R.string.tv_live_hint) }
        info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            // Overscan-safe: 48 dp from the sides, 27 dp from the bottom.
            setPadding(dp(48), dp(48), dp(48), dp(27))
            background = GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, intArrayOf(Color.parseColor("#E6000000"), Color.TRANSPARENT))
            addView(channelView)
            addView(nowView)
            addView(nextView)
            addView(hint, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(12) })
        }
        return info
    }

    private fun tune() {
        channelView.text = names.getOrNull(index).orEmpty()
        nowView.text = ""
        nextView.text = ""
        webView.loadUrl(VirtualLiveActivity.embedUrl(keys[index]))
        showInfo()
    }

    private fun zap(step: Int) {
        if (keys.size < 2) {
            showInfo()
            return
        }
        index = (index + step + keys.size) % keys.size
        stoppedByUser = false
        tune()
    }

    private fun showInfo() {
        info.animate().cancel()
        info.alpha = 1f
        handler.removeCallbacks(hideInfo)
        if (!stoppedByUser) handler.postDelayed(hideInfo, INFO_VISIBLE_MS)
    }

    private fun play() = webView.evaluateJavascript("window.spacifyChannel && window.spacifyChannel.play()", null)

    private fun stop() = webView.evaluateJavascript("window.spacifyChannel && window.spacifyChannel.stop()", null)

    private fun togglePlayback() {
        stoppedByUser = !stoppedByUser
        if (stoppedByUser) stop() else play()
        showInfo()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action != KeyEvent.ACTION_DOWN) {
            return if (event.keyCode == KeyEvent.KEYCODE_BACK) super.dispatchKeyEvent(event) else true
        }
        when (event.keyCode) {
            KeyEvent.KEYCODE_BACK -> return super.dispatchKeyEvent(event)
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_CHANNEL_UP -> zap(-1)
            KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_CHANNEL_DOWN -> zap(1)
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER,
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> togglePlayback()
            KeyEvent.KEYCODE_MEDIA_PLAY -> if (stoppedByUser) togglePlayback() else showInfo()
            KeyEvent.KEYCODE_MEDIA_PAUSE, KeyEvent.KEYCODE_MEDIA_STOP -> if (!stoppedByUser) togglePlayback() else showInfo()
            // Volume and the like stay with the system.
            KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_VOLUME_DOWN, KeyEvent.KEYCODE_VOLUME_MUTE -> return super.dispatchKeyEvent(event)
            else -> showInfo()
        }
        return true
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_INDEX, index)
        outState.putBoolean(STATE_STOPPED, stoppedByUser)
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
        // Back from the home screen: tune in again at the live edge.
        if (!stoppedByUser) play()
    }

    override fun onPause() {
        // Live TV doesn't wait: leaving stops the broadcast rather than pausing it.
        stop()
        webView.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        if (::webView.isInitialized) {
            webView.removeJavascriptInterface("SpacifyChannelHost")
            webView.destroy()
        }
        super.onDestroy()
    }

    /** What the page reports (ChannelEmbedState in spacify's ChannelEmbed.tsx). */
    private fun applyState(state: JsonObject) {
        state.get("channel")?.takeIf { it.isJsonObject }?.asJsonObject?.get("name")?.takeIf { it.isJsonPrimitive }?.asString?.let { channelView.text = it }
        if (state.flag("notFound")) {
            nowView.setText(R.string.channels_not_found)
            nextView.text = ""
            return
        }
        val airing = state.get("airing")?.takeIf { it.isJsonObject }?.asJsonObject
        val next = state.get("next")?.takeIf { it.isJsonObject }?.asJsonObject
        val stopped = state.flag("stopped")
        val title = airing?.get("title")?.takeIf { it.isJsonPrimitive }?.asString
        val show = airing?.get("show")?.takeIf { it.isJsonPrimitive }?.asString?.takeIf { it != title }
        val previous = nowView.text.toString()
        nowView.text = when {
            stopped -> getString(R.string.live_stopped)
            title == null && next != null -> getString(R.string.live_break)
            title == null -> getString(R.string.live_off_air)
            show != null -> getString(R.string.tv_now, "$show · $title")
            else -> getString(R.string.tv_now, title)
        }
        val nextTitle = next?.get("title")?.takeIf { it.isJsonPrimitive }?.asString
        val nextAt = next?.get("startsAt")?.takeIf { it.isJsonPrimitive }?.asString?.let { parseTime(it) }
        nextView.text = if (nextTitle != null && nextAt != null) getString(R.string.live_next, clock.format(nextAt), nextTitle) else ""
        // A new programme starting: show what it is, as a TV does.
        if (previous != nowView.text.toString()) showInfo()
    }

    private fun parseTime(iso: String): Date? = try {
        Date(OffsetDateTime.parse(iso).toInstant().toEpochMilli())
    } catch (e: Exception) {
        null
    }

    /** A boolean field; false when missing or JSON null (asBoolean throws on a JsonNull). */
    private fun JsonObject.flag(key: String): Boolean =
        get(key)?.takeIf { it.isJsonPrimitive }?.asJsonPrimitive?.takeIf { it.isBoolean }?.asBoolean == true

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
                    Log.w("TvLive", "Couldn't apply the channel's state", e)
                }
            }
        }
    }
}
