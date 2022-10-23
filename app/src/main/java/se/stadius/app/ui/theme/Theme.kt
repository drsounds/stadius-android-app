package se.stadius.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import se.stadius.app.AppState
import se.stadius.app.features.theme.ThemeViewModel

private val DarkColorPalette = darkColors(
        primary = Gold28,
        primaryVariant = Purple700,
        secondary = Teal200,
        background = SVTDark
)

private val LightColorPalette = lightColors(
        primary = Purple500,
        primaryVariant = Purple700,
        secondary = Gold200,

        background = Color(0.99f, 0.99f,0.99f, 1f),
    /*
     Other default colors to override,
       surface = Color.White,
       onPrimary = Color.White,
       onSecondary = Color.Black,
       onBackground = Color.Black,
       onSurface = Color.Black,
       */
)

@Composable
fun StadiusTheme(darkTheme: Boolean = isSystemInDarkTheme(), themeViewModel: ThemeViewModel = viewModel(), content: @Composable() () -> Unit) {
    val colors = if (darkTheme) {
        DarkColorPalette
    } else {
        LightColorPalette
    }


    MaterialTheme(
            colors = colors,
            typography = Typography,
            shapes = Shapes,
            content = content
    )
}