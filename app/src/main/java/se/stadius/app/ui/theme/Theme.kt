package se.stadius.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import se.stadius.app.AppState
import se.stadius.app.features.theme.ThemeViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StadiusTheme(defaultDarkTheme: Boolean = isSystemInDarkTheme(), themeViewModel: ThemeViewModel = viewModel(), content: @Composable() () -> Unit) {
    val colorScheme by themeViewModel.colorScheme.observeAsState()
    val lightOrDarkMode by themeViewModel.lightOrDarkMode.observeAsState()
    var primary = Gold28
    var secondary = Purple500
    if (colorScheme != null) {
        primary = colorScheme!!.primaryColor
    }
    if (colorScheme != null) {
        secondary = colorScheme!!.secondaryColor
    }
    val context = LocalContext.current
    val darkColorPalette = darkColorScheme(
        primary = primary,
        secondary = secondary,
        background = Color(0f, 0f, 0f)
    )

   val lightColorPalette = lightColorScheme(
        primary = primary,
        secondary = secondary,

        background = Color(1f, 1f,1f, 1f),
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
    val dynamicColors = isDynamicColors!! && supportsDynamicColor

    var darkTheme = isSystemInDarkTheme()
    if (lightOrDarkMode == "dark") {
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
    MaterialTheme(
            colorScheme = colors,
            typography = Typography,
            shapes = Shapes,
            content = content
    )
}