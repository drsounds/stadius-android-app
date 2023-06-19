package se.stadius.shared.models

import androidx.compose.ui.graphics.Color
import se.stadius.shared.utils.colorFromHTML

class ColorScheme {
    var foreground = "#000"
    var background = "#fff"
    var primary : String = "#00ff00"
    var secondary : String = "#ff0000"
    var tertiary : String = "#0000ff"
    val primaryColor : Color get() = colorFromHTML(primary)
    val secondaryColor : Color get() = colorFromHTML(secondary)
    val tertiaryColor : Color get() = colorFromHTML(tertiary)
    val foregroundColor : Color get() = colorFromHTML(foreground)
    val backgroundColor : Color get() = colorFromHTML(background)
}