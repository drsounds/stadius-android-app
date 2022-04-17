package se.stadius.app.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ExperimentalGraphicsApi

@OptIn(ExperimentalGraphicsApi::class)
fun colorFromHTML(htmlColor : String?) : Color {
    return if (htmlColor != null) {
        Color(android.graphics.Color.parseColor(htmlColor))
    } else {
        Color.hsl(0f, 0f, 1f,0.1f)
    }
}