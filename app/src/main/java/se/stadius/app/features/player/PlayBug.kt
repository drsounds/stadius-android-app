package se.stadius.app.features.player

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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

        /**
         * Pixels per point the bug is drawn at on a picture [width] x [height] px: the picture's own
         * scale, but never under 0.4 dp per point, so it stays readable on phones (the web players'
         * `bugScale()` in drsounds/spacify's VideoPlayer.tsx, where it is 0.4 CSS px).
         */
        fun bugScale(width: Int, height: Int, density: Float): Double =
            maxOf(MIN_DP_PER_POINT * density.toDouble(), referenceScale(width, height))

        /**
         * The bug's size in px, as the web players' CSS draws it: [width] points at [scale], at least
         * 3.5rem (56 dp, [density]) but at most 40 % of the picture's width and height, keeping the
         * image's [aspect] (width / height).
         */
        fun bugSize(widthPoints: Double, scale: Double, aspect: Double, frameWidth: Int, frameHeight: Int, density: Float): Pair<Int, Int> {
            val maxW = frameWidth * 0.4
            val maxH = frameHeight * 0.4
            var w = (widthPoints * scale).coerceAtLeast(minOf(MIN_WIDTH_DP * density.toDouble(), maxW)).coerceAtMost(maxW)
            var h = if (aspect > 0) w / aspect else w
            if (h > maxH) {
                h = maxH
                w = h * aspect
            }
            return w.roundToInt().coerceAtLeast(1) to h.roundToInt().coerceAtLeast(1)
        }

        /**
         * The box (left, top, width, height) around the pixels of an ARGB image [width] px wide whose
         * alpha is above [threshold], or null when it is fully transparent. The bug's offsets reach
         * the mark itself, not the transparent border of its file, like on the web.
         */
        fun opaqueBounds(pixels: IntArray, width: Int, height: Int, threshold: Int = 8): IntArray? {
            var minX = width; var minY = height; var maxX = -1; var maxY = -1
            for (y in 0 until height) {
                for (x in 0 until width) {
                    if ((pixels[y * width + x] ushr 24) > threshold) {
                        if (x < minX) minX = x
                        if (x > maxX) maxX = x
                        if (y < minY) minY = y
                        if (y > maxY) maxY = y
                    }
                }
            }
            return if (maxX < 0) null else intArrayOf(minX, minY, maxX - minX + 1, maxY - minY + 1)
        }

        /** [bitmap] without its transparent border, and the share of its width that's left. */
        fun trimTransparentEdges(bitmap: Bitmap): Pair<Bitmap, Double> {
            val w = bitmap.width
            val h = bitmap.height
            if (w <= 0 || h <= 0 || !bitmap.hasAlpha()) return bitmap to 1.0
            val pixels = IntArray(w * h)
            bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
            val box = opaqueBounds(pixels, w, h) ?: return bitmap to 1.0
            if (box[2] == w && box[3] == h) return bitmap to 1.0
            return Bitmap.createBitmap(bitmap, box[0], box[1], box[2], box[3]) to box[2].toDouble() / w
        }

        private const val MIN_DP_PER_POINT = 0.4
        private const val MIN_WIDTH_DP = 56f

        @Volatile private var cached: PlayBug? = null

        /**
         * The bug last fetched in this process, drawn at once while [load] asks again, or null where
         * the app doesn't play Spacify content or nothing has been fetched yet.
         */
        fun lastKnown(): PlayBug? =
            if (BuildConfig.CONTENT_SERVICE_ID != "spacify") null else cached

        /**
         * The bug as the server has it now, or null where the app doesn't play Spacify content. It is
         * asked for every time a player opens, so a change in the content app's site settings shows
         * on the next video without restarting the app; offline, the last one fetched (else the
         * default dog).
         */
        suspend fun load(context: Context): PlayBug? {
            if (BuildConfig.CONTENT_SERVICE_ID != "spacify") return null
            return try {
                from(SpacifyApi(context.applicationContext).publicPlayBug()).also { cached = it }
            } catch (e: Exception) {
                cached ?: PlayBug()
            }
        }
    }
}

/**
 * Puts the bug on [playerView]'s picture: an ImageView inside ExoPlayer's content frame (the
 * AspectRatioFrameLayout that is exactly the video's picture), shown once [player] has rendered a
 * video frame (never over audio's cover art). It is sized and placed by the same rules as the web
 * players (the live channels' embed among them): [PlayBug.bugScale], [PlayBug.bugSize] and the
 * image's transparent border trimmed off ([PlayBug.trimTransparentEdges]).
 */
object PlayBugOverlay {
    private var imageLoader: ImageLoader? = null

    fun attach(scope: LifecycleCoroutineScope, playerView: View, player: Player) {
        val frame = playerView.findViewById<ViewGroup>(com.google.android.exoplayer2.ui.R.id.exo_content_frame) ?: return
        val context = playerView.context
        val density = context.resources.displayMetrics.density
        val view = frame.findViewWithTag<ImageView>(TAG) ?: ImageView(context).apply {
            tag = TAG
            scaleType = ImageView.ScaleType.FIT_XY
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            visibility = View.GONE
            frame.addView(this)
        }
        var rendered = false
        var bug: PlayBug? = null
        var image: Bitmap? = null
        var widthFactor = 1.0
        fun update() {
            view.visibility = if (rendered && image != null && bug?.show == true) View.VISIBLE else View.GONE
        }
        fun place(frameWidth: Int, frameHeight: Int) {
            val loaded = bug ?: return
            val bitmap = image ?: return
            if (frameWidth <= 0 || frameHeight <= 0) return
            val scale = PlayBug.bugScale(frameWidth, frameHeight, density)
            fun px(points: Double) = (abs(points) * scale).roundToInt()
            val (w, h) = PlayBug.bugSize(loaded.width * widthFactor, scale, bitmap.width.toDouble() / bitmap.height, frameWidth, frameHeight, density)
            val params = FrameLayout.LayoutParams(w, h, loaded.gravity).apply {
                if (loaded.gravity and Gravity.END == Gravity.END) marginEnd = px(loaded.x) else marginStart = px(loaded.x)
                if (loaded.gravity and Gravity.BOTTOM == Gravity.BOTTOM) bottomMargin = px(loaded.y) else topMargin = px(loaded.y)
            }
            val old = view.layoutParams as? FrameLayout.LayoutParams
            if (old == null || old.width != params.width || old.height != params.height || old.gravity != params.gravity ||
                old.marginStart != params.marginStart || old.marginEnd != params.marginEnd ||
                old.topMargin != params.topMargin || old.bottomMargin != params.bottomMargin
            ) {
                view.layoutParams = params
            }
        }
        player.addListener(object : Player.Listener {
            override fun onRenderedFirstFrame() {
                rendered = true
                update()
            }
        })
        // The picture changes size with the video, rotation, full screen and picture-in-picture.
        frame.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
            v.post { place(v.width, v.height) }
        }
        var shownImage: String? = null
        suspend fun show(loaded: PlayBug) {
            if (loaded.image != shownImage) {
                val loader = imageLoader ?: ImageLoader(context.applicationContext).also { imageLoader = it }
                // Software bitmaps, so the transparent border can be read and cut off.
                val drawable = loader.execute(ImageRequest.Builder(context).data(loaded.image).allowHardware(false).build()).drawable
                val bitmap = (drawable as? BitmapDrawable)?.bitmap ?: return
                val (trimmed, factor) = withContext(Dispatchers.Default) { PlayBug.trimTransparentEdges(bitmap) }
                image = trimmed
                widthFactor = factor
                shownImage = loaded.image
                view.setImageBitmap(trimmed)
            }
            bug = loaded
            place(frame.width, frame.height)
            update()
        }
        scope.launch {
            // The last bug at once, then the server's current one (settings may have changed since).
            val known = PlayBug.lastKnown()
            if (known != null) show(known)
            val loaded = PlayBug.load(context) ?: return@launch
            if (loaded != known || image == null) show(loaded)
        }
        update()
    }

    private const val TAG = "play_bug"
}
