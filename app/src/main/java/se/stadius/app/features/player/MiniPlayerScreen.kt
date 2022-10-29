package se.stadius.app.features.player

import android.util.Log
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.playerViewModel

@ExperimentalCoilApi
@Composable
fun MiniPlayerScreen(navController: NavController, model : PlayerViewModel = viewModel()) {
    val position by model.position.observeAsState(1)
    val duration by model.duration.observeAsState(2)
    val item by model.playerItem.observeAsState(null)
    val color by model.color.observeAsState(Color.Gray)
    val foreColor by model.foreColor.observeAsState(MaterialTheme.colorScheme.onSurface)
    val playbackState by model.playbackState.observeAsState(0)
    val isMiniPlayerHidden by model.isMiniPlayerHidden.observeAsState(false)
    val context = LocalContext.current
    if (item != null && color != null && !isMiniPlayerHidden) {
        MiniPlayerView(
            navController,
            playbackState!!,
            item!!,
            color!!,
            foreColor!!,
            duration!!,
            position!!,
            onTogglePlayPause = {
                playerViewModel.togglePlayPause()
            },
            onClose = {
                playerViewModel.closePlayer(context)
            },
            onSkipBack15 = {
                playerViewModel.skip(-15L)
            },
            onSkipForward15 = {
                playerViewModel.skip(+15L)
            },
            onMiniPlayerClicked = {
                playerViewModel.showPlayer()
            },
            onVibrantPaletteReceived = { colors ->
                if (colors != null) {
                    Log.v("MiniPlayer", "Color palette received")
                    model.color.value = Color(colors.getDarkMutedColor(Color.Black.toArgb()))
                    model.foreColor.value =
                        Color(colors.getLightVibrantColor(Color.Gray.toArgb()))
                }
            },
        )
    }
}