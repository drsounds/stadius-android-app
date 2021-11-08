package se.stadius.app.utils

import androidx.compose.ui.graphics.Color

fun colorFromHTML(htmlColor : String?) : Color {
    return if (htmlColor != null) {
        Color(android.graphics.Color.parseColor(htmlColor))
    } else {
        Color.Gray
    }
}