package se.stadius.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp


// Compose's Text() defaults to MaterialTheme.typography.bodyLarge (via
// LocalTextStyle) when no style is passed, and Material3 components
// (buttons, app bars, ...) each pull from their own specific slot - so
// overriding only bodyMedium/titleMedium left every other slot, including
// the one most Text() calls actually use, on the Material3 baseline
// fontFamily. Start from the default Typography() and stamp fonts onto
// every slot so the picked font (AppFont) actually shows up app-wide, keeping the
// two slots' pre-existing fontWeight/fontSize customizations as they were.
private val baseTypography = Typography()

// App-wide text scale on top of the Material3 sizes: every slot's font size
// and line height is multiplied by this, so the whole type ramp shrinks
// together and keeps its proportions. 1f = Material3's own sizes.
private const val FONT_SCALE = 0.92f

private fun TextUnit.scaled(): TextUnit = if (isSpecified) this * FONT_SCALE else this

private fun TextStyle.scaled(): TextStyle =
        copy(fontSize = fontSize.scaled(), lineHeight = lineHeight.scaled())

fun stadiusTypography(fonts: FontFamily): Typography = Typography(
        displayLarge = baseTypography.displayLarge.copy(fontFamily = fonts),
        displayMedium = baseTypography.displayMedium.copy(fontFamily = fonts),
        displaySmall = baseTypography.displaySmall.copy(fontFamily = fonts),
        headlineLarge = baseTypography.headlineLarge.copy(fontFamily = fonts),
        headlineMedium = baseTypography.headlineMedium.copy(fontFamily = fonts),
        headlineSmall = baseTypography.headlineSmall.copy(fontFamily = fonts),
        titleLarge = baseTypography.titleLarge.copy(fontFamily = fonts),
        titleMedium = TextStyle(
            fontFamily = fonts,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        ),
        titleSmall = baseTypography.titleSmall.copy(fontFamily = fonts),
        bodyLarge = baseTypography.bodyLarge.copy(fontFamily = fonts),
        bodyMedium = TextStyle(
            fontFamily = fonts,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp
        ),
        bodySmall = baseTypography.bodySmall.copy(fontFamily = fonts),
        labelLarge = baseTypography.labelLarge.copy(fontFamily = fonts),
        labelMedium = baseTypography.labelMedium.copy(fontFamily = fonts),
        labelSmall = baseTypography.labelSmall.copy(fontFamily = fonts)
).run {
    Typography(
        displayLarge = displayLarge.scaled(),
        displayMedium = displayMedium.scaled(),
        displaySmall = displaySmall.scaled(),
        headlineLarge = headlineLarge.scaled(),
        headlineMedium = headlineMedium.scaled(),
        headlineSmall = headlineSmall.scaled(),
        titleLarge = titleLarge.scaled(),
        titleMedium = titleMedium.scaled(),
        titleSmall = titleSmall.scaled(),
        bodyLarge = bodyLarge.scaled(),
        bodyMedium = bodyMedium.scaled(),
        bodySmall = bodySmall.scaled(),
        labelLarge = labelLarge.scaled(),
        labelMedium = labelMedium.scaled(),
        labelSmall = labelSmall.scaled()
    )
}
