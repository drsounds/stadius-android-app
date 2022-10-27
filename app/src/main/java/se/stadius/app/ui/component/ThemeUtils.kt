import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import se.stadius.app.themeViewModel

@Composable
fun getForegroundColor(): Color {
    return if (themeViewModel.isDynamicColors.value!!) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
}


@Composable
fun getBackgroundColor(): Color {
    return if (themeViewModel.isDynamicColors.value!!) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }
}

@Composable
fun getAccentColor(): Color {
    return if (themeViewModel.isDynamicColors.value!!) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.tertiary
    }
}

@Composable
fun getShimmerColor(): Color {
    return if (themeViewModel.isDynamicColors.value!!) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        Color.Companion.Gray
    }
}