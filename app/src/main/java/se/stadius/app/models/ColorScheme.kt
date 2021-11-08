package se.stadius.app.models

import androidx.compose.ui.graphics.Color
import se.stadius.app.utils.colorFromHTML

data class ColorScheme(
    var primary : String?,
    var secondary : String?,
    var tertiary : String?,
) {
    val primaryColor : Color get() = colorFromHTML(primary)
    val secondaryColor : Color get() = colorFromHTML(secondary)
    val tertiaryColor : Color get() = colorFromHTML(tertiary)

}