package se.stadius.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp


// Compose's Text() defaults to MaterialTheme.typography.bodyLarge (via
// LocalTextStyle) when no style is passed, and Material3 components
// (buttons, app bars, ...) each pull from their own specific slot - so
// overriding only bodyMedium/titleMedium left every other slot, including
// the one most Text() calls actually use, on the Material3 baseline
// fontFamily. Start from the default Typography() and stamp fonts onto
// every slot so the custom font actually shows up app-wide, keeping the
// two slots' pre-existing fontWeight/fontSize customizations as they were.
private val baseTypography = Typography()

val Typography = Typography(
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
)