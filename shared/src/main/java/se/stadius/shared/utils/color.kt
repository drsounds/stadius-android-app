package se.stadius.shared.utils

import android.graphics.Color
import androidx.annotation.ColorInt

/**
 * Code based on https://heyabhi.medium.com/darken-or-lighten-a-color-on-android-programmatically-f3630434bed6
 */
fun lightenColor(@ColorInt color: Int, multiply: Float): Int {
    return Color.HSVToColor(FloatArray(3).apply {
        Color.colorToHSV(color, this)
        this[2] *= multiply
    })
}