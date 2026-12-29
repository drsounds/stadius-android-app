package se.stadius.app.tv.tif

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.media.tv.TvContract
import android.media.tv.TvInputManager
import android.media.tv.TvInputService
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.Surface
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.util.MimeTypes
import com.squareup.picasso.Picasso
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import se.stadius.app.features.player.FastStart
import se.stadius.app.R
import se.stadius.app.features.live.LiveAiring
import se.stadius.app.features.live.LiveChannel
import se.stadius.app.features.live.VirtualSchedule
import se.stadius.app.service.spacify.SpacifyApi
import java.text.DateFormat
import java.util.Date

/**
 * Space Play's TV input (the TV Input Framework): Spacify's public virtual channels as channels of
 * the TV's own live channels app and its guide. [EpgSync] writes the channels and programmes; a
 * [ChannelSession] plays a tuned channel the way the channel's web player does (spacify's
 * ChannelEmbed): it loads the channel's schedule (public_play_channel()), lays it out with
 * [VirtualSchedule] and plays the broadcast on now with ExoPlayer from where it is on the wall
 * clock, moves on to the next broadcast when one ends, and shows the channel's break screen (logo,
 * background, "up next" and its scrolling text) between broadcasts.
 */
class SpacePlayTvInputService : TvInputService() {
    override fun onCreateSession(inputId: String): Session = ChannelSession(this)
}

class ChannelSession(private val context: Context) : TvInputService.Session(context) {
    private companion object {
        const val TAG = "SpacePlayTif"
        const val HOUR_MS = 3_600_000.0

        /** How long a loaded schedule is trusted before it's fetched again. */
        const val RELOAD_MS = 10 * 60_000L

        /** How soon to try again after a stream fails, or to look again with nothing scheduled. */
        const val RETRY_MS = 30_000L
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val handler = Handler(Looper.getMainLooper())
    private val evaluate = Runnable { evaluate() }
    private val clock = DateFormat.getTimeInstance(DateFormat.SHORT)

    private var player: ExoPlayer? = null
    private var surface: Surface? = null
    private var volume = 1f

    private var channelKey: String? = null
    private var channel: LiveChannel? = null
    private var loadedAt = 0L
    private var loadJob: Job? = null

    /** The broadcast the player is on (its key), and whether its file has run out. */
    private var playingKey: String? = null
    private var playingEnded = false

    private var overlay: View? = null
    private var overlayBackground: ImageView? = null
    private var overlayLogo: ImageView? = null
    private var overlayTitle: TextView? = null
    private var overlaySubtitle: TextView? = null
    private var overlayTicker: TextView? = null

    init {
        setOverlayViewEnabled(true)
    }

    // ---- TvInputService.Session ------------------------------------------------------------

    override fun onTune(channelUri: Uri): Boolean {
        stopPlayback()
        handler.removeCallbacks(evaluate)
        loadJob?.cancel()
        channel = null
        channelKey = null
        hideOverlay()
        notifyVideoUnavailable(TvInputManager.VIDEO_UNAVAILABLE_REASON_TUNING)
        // Spacify's channels carry no content ratings to block on.
        notifyContentAllowed()
        loadJob = scope.launch {
            val key = withContext(Dispatchers.IO) { channelKeyOf(channelUri) }
            if (key == null) {
                notifyVideoUnavailable(TvInputManager.VIDEO_UNAVAILABLE_REASON_UNKNOWN)
                return@launch
            }
            channelKey = key
            load(key)
        }
        return true
    }

    override fun onSetSurface(surface: Surface?): Boolean {
        this.surface = surface
        player?.setVideoSurface(surface)
        return true
    }

    override fun onSetStreamVolume(volume: Float) {
        this.volume = volume
        player?.volume = volume
    }

    override fun onSetCaptionEnabled(enabled: Boolean) = Unit

    override fun onRelease() {
        handler.removeCallbacksAndMessages(null)
        scope.cancel()
        player?.release()
        player = null
    }

    override fun onCreateOverlayView(): View = buildOverlay()

    // ---- The schedule ----------------------------------------------------------------------

    /** The channel's key (its slug, identifier or uuid) that [EpgSync] stored on its row. */
    private fun channelKeyOf(channelUri: Uri): String? = try {
        context.contentResolver.query(
            channelUri,
            arrayOf(TvContract.Channels.COLUMN_INTERNAL_PROVIDER_DATA, TvContract.Channels.COLUMN_INTERNAL_PROVIDER_ID),
            null, null, null
        )?.use { cursor ->
            if (!cursor.moveToFirst()) null
            else cursor.getBlob(0)?.toString(Charsets.UTF_8)?.takeIf { it.isNotBlank() } ?: cursor.getString(1)
        }
    } catch (e: Exception) {
        Log.w(TAG, "Couldn't read $channelUri", e)
        null
    }

    private suspend fun load(key: String) {
        val loaded = try {
            SpacifyApi(context.applicationContext).publicPlayChannel(key)?.let { VirtualSchedule.parseChannel(it) }
        } catch (e: Exception) {
            Log.w(TAG, "Couldn't load channel $key", e)
            if (channel == null) {
                showMessage(null, context.getString(R.string.tv_failed), null)
                notifyVideoAvailable()
                handler.postDelayed({ reload() }, RETRY_MS)
            }
            return
        }
        if (key != channelKey) return
        if (loaded == null) {
            // No longer public: the guide is out of date.
            EpgSyncJobService.syncSoon(context)
            stopPlayback()
            showMessage(null, context.getString(R.string.channels_not_found), null)
            notifyVideoAvailable()
            return
        }
        channel = loaded
        loadedAt = System.currentTimeMillis()
        evaluate()
    }

    private fun reload() {
        val key = channelKey ?: return
        if (loadJob?.isActive == true) return
        loadJob = scope.launch { load(key) }
    }

    /** Plays what's on now, or shows the break, and comes back when that changes. */
    private fun evaluate() {
        handler.removeCallbacks(evaluate)
        val channel = channel ?: return
        val now = System.currentTimeMillis()
        if (now - loadedAt > RELOAD_MS) reload()
        val timeline = VirtualSchedule.timeline(channel, now - 12 * HOUR_MS, now + 48 * HOUR_MS)
        val airing = VirtualSchedule.airingAt(timeline, now.toDouble())
        val next = timeline.firstOrNull { it.startMs > now }
        val wakeAt = (airing?.endMs ?: next?.startMs)?.toLong()
        handler.postDelayed(evaluate, ((wakeAt ?: (now + RETRY_MS)) - now).coerceIn(500L, RELOAD_MS))

        when {
            airing == null -> {
                stopPlayback()
                showBreak(channel, next)
                notifyVideoAvailable()
            }
            airing.key == playingKey -> {
                // Still on; a file that ran out before its slot ends shows the break until then.
                if (playingEnded) showBreak(channel, next)
            }
            airing.item.streamUrl == null -> {
                // Not available here (outside its release windows, or no file).
                stopPlayback()
                showMessage(channel, airing.title, context.getString(R.string.tv_not_playable))
                notifyVideoAvailable()
            }
            else -> play(airing, now)
        }
    }

    private fun play(airing: LiveAiring, now: Long) {
        val url = airing.item.streamUrl ?: return
        val positionMs = ((airing.offset + (now - airing.startMs) / 1000.0) * 1000).toLong().coerceAtLeast(0)
        val item = MediaItem.Builder()
            .setUri(url)
            .apply {
                if (airing.item.streamContentType == "application/x-mpegURL" || url.contains(".m3u8")) setMimeType(MimeTypes.APPLICATION_M3U8)
            }
            .build()
        val exo = player ?: FastStart.configure(ExoPlayer.Builder(context), context).build().also { created ->
            player = created
            created.setVideoSurface(surface)
            created.addListener(listener)
        }
        playingKey = airing.key
        playingEnded = false
        exo.volume = volume
        exo.setMediaSource(FastStart.mediaSource(context, item), positionMs)
        exo.playWhenReady = true
        exo.prepare()
        notifyVideoUnavailable(TvInputManager.VIDEO_UNAVAILABLE_REASON_BUFFERING)
    }

    private fun stopPlayback() {
        playingKey = null
        playingEnded = false
        player?.stop()
        player?.clearMediaItems()
    }

    private val listener = object : Player.Listener {
        override fun onRenderedFirstFrame() {
            hideOverlay()
            notifyVideoAvailable()
        }

        override fun onPlaybackStateChanged(state: Int) {
            val exo = player ?: return
            when (state) {
                Player.STATE_BUFFERING -> if (playingKey != null) notifyVideoUnavailable(TvInputManager.VIDEO_UNAVAILABLE_REASON_BUFFERING)
                Player.STATE_READY -> {
                    notifyVideoAvailable()
                    // Sound only: the programme's picture instead.
                    if (exo.videoFormat == null) showArtwork() else hideOverlay()
                }
                Player.STATE_ENDED -> {
                    playingEnded = true
                    evaluate()
                }
                else -> Unit
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            Log.w(TAG, "Couldn't play the broadcast", error)
            val channel = channel
            stopPlayback()
            showMessage(channel, null, context.getString(R.string.tv_not_playable))
            notifyVideoAvailable()
            handler.removeCallbacks(evaluate)
            handler.postDelayed(evaluate, RETRY_MS)
        }
    }

    // ---- The overlay: break screen, messages and artwork ------------------------------------

    private fun dp(value: Int): Int = (value * context.resources.displayMetrics.density).toInt()

    private fun buildOverlay(): View {
        fun text(sizeSp: Float, color: Int) = TextView(context).apply {
            setTextColor(color)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
            gravity = Gravity.CENTER
            setShadowLayer(4f, 0f, 1f, Color.BLACK)
        }
        val backdrop = ImageView(context).apply { scaleType = ImageView.ScaleType.CENTER_CROP }
        val logo = ImageView(context).apply { scaleType = ImageView.ScaleType.FIT_CENTER }
        val title = text(28f, Color.WHITE)
        val subtitle = text(20f, Color.parseColor("#DDDDDD"))
        val ticker = TextView(context).apply {
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            isSingleLine = true
            ellipsize = TextUtils.TruncateAt.MARQUEE
            marqueeRepeatLimit = -1
            setHorizontallyScrolling(true)
            setPadding(dp(48), dp(10), dp(48), dp(10))
            setBackgroundColor(Color.parseColor("#99000000"))
        }
        val center = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(logo, LinearLayout.LayoutParams(dp(160), dp(160)).apply { bottomMargin = dp(24) })
            addView(title)
            addView(subtitle)
        }
        val root = FrameLayout(context).apply {
            setBackgroundColor(Color.BLACK)
            visibility = View.GONE
            addView(backdrop, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
            addView(View(context).apply {
                background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(Color.parseColor("#33000000"), Color.parseColor("#99000000")))
            }, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
            addView(center, FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER))
            addView(ticker, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM))
        }
        overlay = root
        overlayBackground = backdrop
        overlayLogo = logo
        overlayTitle = title
        overlaySubtitle = subtitle
        overlayTicker = ticker
        return root
    }

    private fun hideOverlay() {
        overlay?.visibility = View.GONE
    }

    /** The channel's break screen with what's up next (or "off air" with nothing scheduled). */
    private fun showBreak(channel: LiveChannel, next: LiveAiring?) {
        val title = if (next != null) context.getString(R.string.live_up_next) else context.getString(R.string.live_off_air)
        val subtitle = next?.let { context.getString(R.string.tv_at, clock.format(Date(it.startMs.toLong())), it.title) }
        showMessage(channel, title, subtitle)
    }

    /** The break screen's look (the channel's colour, background and logo) with [title] and [subtitle]. */
    private fun showMessage(channel: LiveChannel?, title: String?, subtitle: String?) {
        val root = overlay ?: return
        val look = channel?.interstitial
        root.setBackgroundColor(look?.color?.let { runCatching { Color.parseColor(it) }.getOrNull() } ?: Color.BLACK)
        overlayBackground?.let { image(it, look?.backgroundUrl) }
        overlayLogo?.let { image(it, look?.logoUrl ?: channel?.imageUrl) }
        overlayTitle?.apply { text = title.orEmpty(); visibility = if (title.isNullOrEmpty()) View.GONE else View.VISIBLE }
        overlaySubtitle?.apply { text = subtitle.orEmpty(); visibility = if (subtitle.isNullOrEmpty()) View.GONE else View.VISIBLE }
        overlayTicker?.apply {
            val ticker = look?.text?.takeIf { it.isNotBlank() }
            text = ticker.orEmpty()
            visibility = if (ticker == null) View.GONE else View.VISIBLE
            // A marquee only scrolls while selected.
            isSelected = ticker != null
        }
        root.visibility = View.VISIBLE
    }

    /** A sound-only broadcast: its picture full screen, with its title. */
    private fun showArtwork() {
        val channel = channel ?: return
        val now = System.currentTimeMillis().toDouble()
        val airing = VirtualSchedule.airingAt(VirtualSchedule.timeline(channel, now - 12 * HOUR_MS, now + HOUR_MS), now)
        showMessage(channel, airing?.title, airing?.item?.showTitle?.takeIf { it != airing.title })
        overlayBackground?.let { image(it, airing?.item?.imageUrl ?: channel.interstitial.backgroundUrl) }
    }

    private fun image(view: ImageView, url: String?) {
        if (url.isNullOrBlank()) {
            Picasso.get().cancelRequest(view)
            view.setImageDrawable(null)
            view.visibility = View.GONE
        } else {
            view.visibility = View.VISIBLE
            Picasso.get().load(url).into(view)
        }
    }
}
