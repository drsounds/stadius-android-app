@file:Suppress("OPT_IN_IS_NOT_ENABLED")

package se.stadius.app.features.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.themeViewModel
import se.stadius.app.ui.theme.StadiusTheme

private const val SKIP_MS = 15_000L

/** The full-size audio player over everything, opened from the mini player; back or the down arrow closes it. */
@ExperimentalCoilApi
@Composable
fun PlayerScreen(navController: NavController, onDismissRequest: () -> Unit, model : PlayerViewModel = viewModel()) {
    val position by model.position.observeAsState(0L)
    val duration by model.duration.observeAsState(0L)
    val item by model.playerItem.observeAsState(null)
    val color by model.color.observeAsState(Color.DarkGray)
    val playbackState by model.playbackState.observeAsState(0)
    val context = LocalContext.current
    val current = item
    if (current == null) {
        // Nothing loaded (the player was closed): nothing to show.
        LaunchedEffect(Unit) { onDismissRequest() }
        return
    }
    Dialog(
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
        onDismissRequest = onDismissRequest
    ) {
        StadiusTheme(
            defaultDarkTheme = true,
            themeViewModel = themeViewModel
        ) {
            AudioPlayerView(
                navController = navController,
                playbackState = playbackState ?: 0,
                duration = duration ?: 0L,
                position = position ?: 0L,
                item = current,
                color = color ?: Color.DarkGray,
                onTogglePlayPause = { model.togglePlayPause() },
                onSeeked = { p -> model.seekTo(p) },
                onSkipBack = { model.skip(-SKIP_MS) },
                onSkipForward = { model.skip(SKIP_MS) },
                onShareClicked = { model.startShare(context) },
                onDismissRequest = onDismissRequest,
                onVibrantPaletteReceived = { colors ->
                    if (colors != null) {
                        model.color.value = Color(colors.getDarkMutedColor(colors.getDarkVibrantColor(Color.DarkGray.toArgb())))
                    }
                }
            )
        }
    }
}
