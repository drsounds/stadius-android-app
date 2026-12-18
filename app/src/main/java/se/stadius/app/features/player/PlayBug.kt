package se.stadius.app.features.player

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.lifecycle.LifecycleCoroutineScope
import coil.ImageLoader
import coil.request.ImageRequest
import com.google.android.exoplayer2.Player
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import kotlinx.coroutines.launch
import se.stadius.app.BuildConfig
import se.stadius.app.service.spacify.SpacifyApi
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * The bug: the small mark (Space Play's dog) drawn over the picture of every Spacify video and
 * episode, in place of the watermark Mux used to burn into uploads. Spacify's content app site
 * settings decide it and `public_play_bug()` hands it out (migration
 * 20261218120000_play_bug_overlay.sql in drsounds/spacify); the web players and the live channel
 * embed (VirtualLiveActivity, TvLiveActivity) draw the same one.
 *
 * Width and offsets are measured on the video's own picture - ExoPlayer's content frame, which
 * `resize_mode="fit"` sizes to the video's aspect ratio inside the player - and scale with it, like
 * the watermark Mux used to burn in: they are points of the picture as if it were 1920x1080
 * (1080x1920 upright, [referenceScale]), so the bug is the same share of the picture on a phone and
 * a TV, and the same as on the web. A positive x is from the left edge, a negative one from the
 * right edge; a positive y from the top, a negative one from the bottom.
 */
data class PlayBug(
    val show: Boolean = true,
    val image: String = DEFAULT_IMAGE,
    val width: Double = 160.0,
    val x: Double = -28.0,
    val y: Double = 28.0,
) {
    /** Gravity of the corner the offsets are measured from. */
    val gravity: Int
        get() = (if (x < 0 || isNegativeZero(x)) Gravity.END else Gravity.START) or
            (if (y < 0 || isNegativeZero(y)) Gravity.BOTTOM else Gravity.TOP)

    companion object {
        const val DEFAULT_IMAGE = "https://app.spacify.se/watermarks/dog.png"
        /**
         * Pixels per point for a picture drawn [width] x [height] px: points are those of the
         * picture scaled to fit 1920x1080 (landscape and square) or 1080x1920 (upright).
         */
        fun referenceScale(width: Int, height: Int): Double {
            if (width <= 0 || height <= 0) return 0.0
            return if (width >= height) maxOf(width / 1920.0, height / 1080.0)
            else maxOf(width / 1080.0, height / 1920.0)
        }

        private fun isNegativeZero(value: Double) = value == 0.0 && 1.0 / value < 0

        private fun JsonObject.number(key: String): Double? {
            val e: JsonElement = get(key)?.takeUnless { it.isJsonNull } ?: return null
            return runCatching { e.asDouble }.getOrNull()?.takeIf { it.isFinite() }
        }

        /** public_play_bug()'s answer, with defaults for anything missing. */
        fun from(json: JsonObject?): PlayBug {
            if (json == null) return PlayBug()
            val defaults = PlayBug()
            return PlayBug(
                show = json.get("show")?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isBoolean }?.asBoolean ?: defaults.show,
                image = json.get("image")?.takeIf { it.isJsonPrimitive }?.asString?.takeIf { it.startsWith("https://") } ?: defaults.image,
                width = (json.number("width") ?: defaults.width).coerceAtLeast(1.0),
                x = json.number("x") ?: defaults.x,
                y = json.number("y") ?: defaults.y,
            )
        }

        @Volatile private var cached: PlayBug? = null

        /** The bug (asked for once per process), or null where the app doesn't play Spacify content. */
        suspend fun load(context: Context): PlayBug? {
            if (BuildConfig.CONTENT_SERVICE_ID != "spacify") return null
            cached?.let { return it }
            val bug = try {
                from(SpacifyApi(context.applicationContext).publicPlayBug())
            } catch (e: Exception) {
                // Offline or an older server: the default dog, asked again next time.
                return PlayBug()
            }
            cached = bug
            return bug
        }
    }
}

/**
 * Puts the bug on [playerView]'s picture: an ImageView inside ExoPlayer's content frame (the
 * AspectRatioFrameLayout that is exactly the video's picture), shown once [player] has rendered a
 * video frame (never over audio's cover art).
 */
object PlayBugOverlay {
    private var imageLoader: ImageLoader? = null

    fun attach(scope: LifecycleCoroutineScope, playerView: View, player: Player) {
        val frame = playerView.findViewById<ViewGroup>(com.google.android.exoplayer2.ui.R.id.exo_content_frame) ?: return
        val context = playerView.context
        val view = frame.findViewWithTag<ImageView>(TAG) ?: ImageView(context).apply {
            tag = TAG
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            alpha = 0.85f
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            visibility = View.GONE
            frame.addView(this)
        }
        var rendered = false
        var bug: PlayBug? = null
        fun update() {
            view.visibility = if (rendered && bug?.show == true) View.VISIBLE else View.GONE
        }
        player.addListener(object : Player.Listener {
            override fun onRenderedFirstFrame() {
                rendered = true
                update()
            }
        })
        scope.launch {
            val loaded = PlayBug.load(context) ?: return@launch
            bug = loaded
            fun place(frameWidth: Int, frameHeight: Int) {
                val scale = PlayBug.referenceScale(frameWidth, frameHeight)
                fun px(points: Double) = (abs(points) * scale).roundToInt()
                val params = FrameLayout.LayoutParams(px(loaded.width).coerceAtLeast(1), ViewGroup.LayoutParams.WRAP_CONTENT, loaded.gravity).apply {
                    if (loaded.gravity and Gravity.END == Gravity.END) marginEnd = px(loaded.x) else marginStart = px(loaded.x)
                    if (loaded.gravity and Gravity.BOTTOM == Gravity.BOTTOM) bottomMargin = px(loaded.y) else topMargin = px(loaded.y)
                }
                val old = view.layoutParams as? FrameLayout.LayoutParams
                if (old == null || old.width != params.width || old.gravity != params.gravity ||
                    old.marginStart != params.marginStart || old.marginEnd != params.marginEnd ||
                    old.topMargin != params.topMargin || old.bottomMargin != params.bottomMargin
                ) {
                    view.layoutParams = params
                }
            }
            place(frame.width, frame.height)
            // The picture changes size with the video, rotation, full screen and picture-in-picture.
            frame.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
                v.post { place(v.width, v.height) }
            }
            val loader = imageLoader ?: ImageLoader(context.applicationContext).also { imageLoader = it }
            loader.enqueue(ImageRequest.Builder(context).data(loaded.image).target(view).build())
            update()
        }
        update()
    }

    private const val TAG = "play_bug"
}
