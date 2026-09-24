package se.stadius.app.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Black text on white in light mode, white text on black in dark mode.
@Composable
fun TertiaryFilledButton(
    modifier: Modifier = Modifier,
    label : String? = null,
    onClick : () -> Unit = {},
    disabled: Boolean = false,
    content: @Composable () -> Unit = {}
) {
    // Derived from the active color scheme rather than isSystemInDarkTheme()
    // so the app's own day/night setting is respected.
    val isDarkTheme = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    FilledButton(
        modifier = modifier,
        label = label,
        onClick = onClick,
        disabled = disabled,
        containerColor = if (isDarkTheme) Color.Black else Color.White,
        contentColor = if (isDarkTheme) Color.White else Color.Black,
        content = content
    )
}
