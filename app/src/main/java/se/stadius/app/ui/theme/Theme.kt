package se.stadius.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import se.stadius.app.AppState
import se.stadius.app.features.theme.ThemeViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StadiusTheme(defaultDarkTheme: Boolean = isSystemInDarkTheme(), themeViewModel: ThemeViewModel = viewModel(), content: @Composable() () -> Unit) {
    val colorScheme by themeViewModel.colorScheme.observeAsState()
    val lightOrDarkMode by themeViewModel.lightOrDarkMode.observeAsState()
    val backgroundTintColor by themeViewModel.backgroundTintColor.observeAsState()
    val appFont by themeViewModel.appFont.observeAsState(AppFont.DEFAULT)
    val typography = remember(appFont) { stadiusTypography(appFont.family) }
    var tertiary = Gold28
    if (colorScheme != null) {
        tertiary = colorScheme!!.tertiaryColor
    }
    val context = LocalContext.current
    val darkColorPalette = darkColorScheme(
        tertiary = tertiary,
        background = applyBackgroundTint(Color(0.09f, 0.09f, 0.1f), backgroundTintColor)
    )

   val lightColorPalette = lightColorScheme(
        tertiary = tertiary,
        background = applyBackgroundTint(Color(0.95f, 0.95f, 0.95f, 1f), backgroundTintColor),
        /*
         Other default colors to override,
           surface = Color.White,
           onPrimary = Color.White,
           onSecondary = Color.Black,
           onBackground = Color.Black,
           onSurface = Color.Black,
           */
    )
    val isDynamicColors by themeViewModel.isDynamicColors.observeAsState()
    val supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val dynamicColors = supportsDynamicColor&& isDynamicColors!!

    var darkTheme = defaultDarkTheme
    if (lightOrDarkMode == "night") {
        darkTheme = true
    } else if (lightOrDarkMode == "day") {
        darkTheme = false
    }

    val colors : ColorScheme = when {
        dynamicColors && darkTheme -> dynamicDarkColorScheme(context)
        dynamicColors && !darkTheme -> dynamicLightColorScheme(context)
        darkTheme -> darkColorPalette
                else -> lightColorPalette
    }
    CompositionLocalProvider(LocalAppFont provides appFont) {
        MaterialTheme(
            colorScheme = colors,
            typography = typography,
            shapes = Shapes,
            content = content
        )
    }
}

// A subtle blend, not a full color replacement - the settings option is a
// "little bg tint", applied on top of the normal light/dark background
// rather than swapping it out entirely. An unset or unparsable tint leaves
// the base background untouched.
private fun applyBackgroundTint(base: Color, tintHex: String?): Color {
    if (tintHex.isNullOrBlank()) return base
    return try {
        lerp(base, Color(android.graphics.Color.parseColor(tintHex)), 0.08f)
    } catch (e: IllegalArgumentException) {
        base
    }
}