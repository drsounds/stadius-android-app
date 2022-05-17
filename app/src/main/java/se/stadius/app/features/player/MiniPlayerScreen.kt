package se.stadius.app.features.player

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.media.session.PlaybackState
import android.os.IBinder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.models.Enclosure
import se.stadius.app.playerViewModel
import se.stadius.app.service.AudioPlayerService
import se.stadius.app.ui.views.MiniPlayerView

@ExperimentalCoilApi
@Composable
fun MiniPlayerScreen(navController: NavController, miniModel : MiniPlayerViewModel = viewModel(), model : PlayerViewModel = viewModel()) {
    val position by model.position.observeAsState(1)
    val duration by model.duration.observeAsState(2)
    val playable by model.playable.observeAsState(null)
    val playableContext by model.playableContext.observeAsState(null)
    val color by miniModel.color.observeAsState(Color.Gray)
    val foreColor by miniModel.foreColor.observeAsState(Color.White)
    val playbackState by model.playbackState.observeAsState(0)
    val isMiniPlayerHidden by model.isMiniPlayerHidden.observeAsState(false)
    val context = LocalContext.current
    if (playable != null && playableContext != null && color != null && !isMiniPlayerHidden) {
        MiniPlayerView(
            navController,
            playbackState!!,
            playable!!,
            playableContext!!,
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
            onVibrantPaletteReceived = { colors ->
                if (colors != null) {
                    miniModel.color.value = Color(colors.getDarkMutedColor(Color.Black.toArgb()))
                    miniModel.foreColor.value = Color(colors.getLightVibrantColor(Color.White.toArgb()))
                }
            }
        )
    }
}