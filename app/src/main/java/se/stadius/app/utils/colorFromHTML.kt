package se.stadius.app.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ExperimentalGraphicsApi
import androidx.compose.ui.graphics.toArgb
import okhttp3.internal.toHexString

@OptIn(ExperimentalGraphicsApi::class)
fun colorFromHTML(htmlColor : String?) : Color {
    return try {
        if (htmlColor != null) {
            Color(android.graphics.Color.parseColor(htmlColor))
        } else {
            Color.hsl(0f, 0f, 1f,0.1f)
        }
    } catch (e: Exception) {
        Color.Transparent
    }
}
@OptIn(ExperimentalGraphicsApi::class)
fun colorToHTML(color : Color?) : String {
    return "#" + color?.toArgb()?.toHexString() ?: return "#00000ff"
}