package se.stadius.app.models

import androidx.compose.ui.graphics.Color
import se.stadius.app.utils.colorFromHTML

data class StoryletObject(
    val name: String?,
    val description: String?,
    val type: String?,
    val colorHex : String?,
    val theme : String? = "dark",
    val url: String?,
    val imageUrl: String?,
    val canvasObject: CanvasObject?,
    val colorScheme: ColorScheme?
) {
    val color : Color
        get() : Color {
        return colorFromHTML(colorHex)
    }
}