package se.stadius.app.features.storylet

import se.stadius.app.features.player.PlayerViewModel
import se.stadius.app.ui.views.MiniStoryletPlayerView

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.media.session.PlaybackState
import android.os.IBinder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.playerViewModel

@ExperimentalCoilApi
@Composable
fun MiniStoryletPlayerScreen(navController: NavController, model : StoryletViewModel = viewModel()) {
    val position by model.position.observeAsState(1)
    val duration by model.duration.observeAsState(2)
    val item by model.playerItem.observeAsState(null)
    val color by model.color.observeAsState(Color.Transparent)
    val playbackState by model.playbackState.observeAsState(0)
    val isMiniPlayerHidden by model.isMiniPlayerHidden.observeAsState(false)
    val context = LocalContext.current
    if (item != null && color != null && !isMiniPlayerHidden) {
        MiniStoryletPlayerView(
            navController,
            playbackState!!,
            item!!,
            color!!,
            duration!!,
            position!!,
            onTogglePlayPause = {
                playerViewModel.togglePlayPause()
            },
            onClose = {
                playerViewModel.closePlayer(context)
            }
        )
    }
}