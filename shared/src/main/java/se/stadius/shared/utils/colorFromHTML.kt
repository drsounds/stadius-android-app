package se.stadius.shared.utils

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ExperimentalGraphicsApi
import androidx.compose.ui.graphics.toArgb
import getBackgroundColor
import getForegroundColor
import okhttp3.internal.toHexString

fun colorFromHTML(htmlColor : String?) : Color {
    return try {
        if (htmlColor != null) {
            Log.v("htmlColor", htmlColor)
            Color(android.graphics.Color.parseColor(htmlColor))
        } else {
            Color.hsl(0.5f, 0.5f, 0.5f,1f)
        }
    } catch (e: Exception) {
        Color.Transparent
    }
}

@Composable
fun renderColorFromHtml(htmlColor: String?) : Color {
    if (htmlColor != null) {
        return when (htmlColor) {
            "CanvasText" -> getForegroundColor()
            "Canvas" -> getBackgroundColor()
            else -> Color(android.graphics.Color.parseColor(htmlColor))
        }
    }
    return Color.Gray
}

@OptIn(ExperimentalGraphicsApi::class)
fun colorToHTML(color : Color?) : String {
    return "#" + color?.toArgb()?.toHexString() ?: return "#00000ff"
}