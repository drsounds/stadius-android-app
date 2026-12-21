package se.stadius.app.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import se.stadius.app.R

/**
 * The app fonts the user can pick in App preferences › Appearance › Font
 * (the "font" preference). [key] is the stored preference value, [regular]
 * the plain-text weight for views outside Compose (HtmlText's TextView).
 */
enum class AppFont(val key: String, val family: FontFamily, val regular: Int) {
    NUNITO(
        "nunito",
        FontFamily(
            Font(R.font.nunito_regular, weight = FontWeight.Normal),
            Font(R.font.nunito_medium, weight = FontWeight.Medium),
            Font(R.font.nunito_semibold, weight = FontWeight.SemiBold),
            Font(R.font.nunito_bold, weight = FontWeight.Bold),
            Font(R.font.nunito_extrabold, weight = FontWeight.ExtraBold),
            Font(R.font.nunito_black, weight = FontWeight.Black),
        ),
        R.font.nunito_regular
    ),
    BUNGALOW(
        "bungalow",
        FontFamily(
            Font(R.font.bungalow_sans_regular, weight = FontWeight.Normal),
            Font(R.font.bungalow_sans_bold, weight = FontWeight.Bold),
            Font(R.font.bungalow_sans_bold, weight = FontWeight.ExtraBold),
            Font(R.font.bungalow_sans_bold, weight = FontWeight.Black),
        ),
        R.font.bungalow_sans_regular
    );

    companion object {
        val DEFAULT = NUNITO
        fun fromKey(key: String?): AppFont = values().firstOrNull { it.key == key } ?: DEFAULT
    }
}

/** The font picked in the preferences, for views that can't read it from MaterialTheme. */
val LocalAppFont = staticCompositionLocalOf { AppFont.DEFAULT }
