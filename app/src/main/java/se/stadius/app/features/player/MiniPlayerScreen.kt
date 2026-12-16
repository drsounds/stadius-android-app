package se.stadius.app.features.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi

/** The audio player's bar above the tab bar, on every view that shows it, while something is loaded. */
@ExperimentalCoilApi
@Composable
fun MiniPlayerScreen(navController: NavController, model : PlayerViewModel = viewModel(), modifier: Modifier = Modifier) {
    val position by model.position.observeAsState(0L)
    val duration by model.duration.observeAsState(0L)
    val item by model.playerItem.observeAsState(null)
    val color by model.color.observeAsState(Color.DarkGray)
    val playbackState by model.playbackState.observeAsState(0)
    val isMiniPlayerHidden by model.isMiniPlayerHidden.observeAsState(false)
    val current = item ?: return
    if (isMiniPlayerHidden == true) return
    MiniPlayerView(
        modifier = modifier,
        playbackState = playbackState ?: 0,
        item = current,
        color = color ?: Color.DarkGray,
        duration = duration ?: 0L,
        position = position ?: 0L,
        onTogglePlayPause = { model.togglePlayPause() },
        onMiniPlayerClicked = { model.showPlayer() },
        onVibrantPaletteReceived = { colors ->
            if (colors != null) {
                // Dark enough for the white text, like Spotify's tinted bar.
                model.color.value = Color(colors.getDarkMutedColor(colors.getDarkVibrantColor(Color.DarkGray.toArgb())))
                model.foreColor.value = Color.White
            }
        },
    )
}
