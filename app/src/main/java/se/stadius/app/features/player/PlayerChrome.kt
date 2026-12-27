package se.stadius.app.features.player

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.content.Context
import android.graphics.Color
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.preference.PreferenceManager
import se.stadius.app.R

/**
 * What every video player's overlay shares (VideoPlayerActivity and
 * VirtualLiveActivity): the tinted title bar at the top and the way the
 * controls fade in and out.
 */
object PlayerChrome {
    const val TRANSITION_DURATION_MS = 260L
    // Only a little: the controls shrink to 97 % while they fade out and grow
    // back from there while they fade in.
    const val HIDDEN_SCALE = 0.97f

    // The app's dark background, ui/theme/Theme.kt's, with the settings'
    // background tint blended in the same 8 %, so the player's title bar has
    // the colour the rest of the app has in dark mode. Players are always dark.
    private const val DARK_BACKGROUND = 0xFF17171A.toInt()
    private const val BACKGROUND_TINT_AMOUNT = 0.08f

    fun titleBarColor(context: Context): Int {
        val tintHex = PreferenceManager.getDefaultSharedPreferences(context)
            .getString("background_tint_color", null)
        if (tintHex.isNullOrBlank()) return DARK_BACKGROUND
        return try {
            ColorUtils.blendARGB(DARK_BACKGROUND, Color.parseColor(tintHex), BACKGROUND_TINT_AMOUNT)
        } catch (e: IllegalArgumentException) {
            DARK_BACKGROUND
        }
    }

    /**
     * Pads the full-bleed overlay clear of the system bars on every side but
     * the top, and gives its title bar (R.id.topControlsLayout) the tinted
     * background, reaching up under the status bar with the status bar's
     * height as padding so the bar's colour runs to the top of the screen.
     */
    fun setUpOverlay(overlay: View) {
        val titleBar = overlay.findViewById<View>(R.id.topControlsLayout)
        titleBar?.setBackgroundColor(titleBarColor(overlay.context))
        val titleBarPadding = titleBar?.let { intArrayOf(it.paddingLeft, it.paddingTop, it.paddingRight, it.paddingBottom) }
        ViewCompat.setOnApplyWindowInsetsListener(overlay) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            if (titleBar != null && titleBarPadding != null) {
                v.setPadding(bars.left, 0, bars.right, bars.bottom)
                titleBar.setPadding(titleBarPadding[0], titleBarPadding[1] + bars.top, titleBarPadding[2], titleBarPadding[3])
            } else {
                v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            }
            insets
        }
        ViewCompat.requestApplyInsets(overlay)
    }

    /** Fades the overlay in while its parts grow back from a hair smaller to full size. */
    fun fadeIn(overlay: View, parts: List<View?>) {
        overlay.animate().cancel()
        parts.forEach { it?.animate()?.cancel() }
        if (overlay.visibility != View.VISIBLE) {
            overlay.alpha = 0f
            parts.forEach { it?.setScale(HIDDEN_SCALE) }
        }
        overlay.visibility = View.VISIBLE
        val interpolator = DecelerateInterpolator()
        overlay.animate().alpha(1f).setDuration(TRANSITION_DURATION_MS)
            .setInterpolator(interpolator).setListener(null).start()
        parts.forEach {
            it ?: return@forEach
            it.translationY = 0f
            it.animate().scaleX(1f).scaleY(1f).setDuration(TRANSITION_DURATION_MS)
                .setInterpolator(interpolator).start()
        }
    }

    /** Fades the overlay out while its parts shrink a hair, then hides it. */
    fun fadeOut(overlay: View, parts: List<View?>) {
        overlay.animate().cancel()
        parts.forEach { it?.animate()?.cancel() }
        val interpolator = AccelerateInterpolator()
        overlay.animate().alpha(0f).setDuration(TRANSITION_DURATION_MS)
            .setInterpolator(interpolator)
            .setListener(object : AnimatorListenerAdapter() {
                private var cancelled = false
                override fun onAnimationCancel(animation: Animator) {
                    cancelled = true
                }
                override fun onAnimationEnd(animation: Animator) {
                    if (!cancelled) overlay.visibility = View.GONE
                }
            }).start()
        parts.forEach {
            it ?: return@forEach
            it.translationY = 0f
            it.animate().scaleX(HIDDEN_SCALE).scaleY(HIDDEN_SCALE).setDuration(TRANSITION_DURATION_MS)
                .setInterpolator(interpolator).start()
        }
    }

    private fun View.setScale(scale: Float) {
        scaleX = scale
        scaleY = scale
    }
}
