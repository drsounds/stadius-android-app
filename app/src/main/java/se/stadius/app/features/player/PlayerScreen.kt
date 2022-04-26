package se.stadius.app.features.player

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.media.session.PlaybackState
import android.os.IBinder
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.material.CircularProgressIndicator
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
import com.google.accompanist.pager.ExperimentalPagerApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.miniPlayerViewModel
import se.stadius.app.models.Enclosure
import se.stadius.app.playerViewModel
import se.stadius.app.service.AudioPlayerService
import se.stadius.app.ui.views.PlayerView
import kotlin.time.ExperimentalTime

@ExperimentalTime
@ExperimentalPagerApi
@ExperimentalAnimationApi
@ExperimentalCoilApi
@Composable
fun PlayerScreen(navController: NavController, model : PlayerViewModel = viewModel()) {
    val position by model.position.observeAsState(0)
    val duration by model.duration.observeAsState(0)
    val item by model.playerItem.observeAsState(null)
    val color by model.color.observeAsState(Color.Transparent)
    val foreColor by model.foreColor.observeAsState(Color.White)
    val playbackState by model.playbackState.observeAsState(0)
    val context = LocalContext.current
    if (item != null && color != null) {
        PlayerView(
            navController,
            playbackState,
            duration!!,
            position!!,
            item!!,
            color!!,
            foreColor!!,
            onTogglePlayPause = {
                playerViewModel.togglePlayPause()
            },
            onSeeked = { p ->
                playerViewModel.seekTo(p)
            },
            onSkipBack15 = {
                playerViewModel.skip(-15L)
            },
            onSkipForward15 = {
                playerViewModel.skip(+15L)
            },
            onVibrantPaletteReceived = { colors ->
                if (colors != null) {
                    model.color.value = Color(colors.getDarkMutedColor(Color.Black.toArgb()))
                    model.foreColor.value = Color(colors.getLightVibrantColor(Color.White.toArgb()))
                    miniPlayerViewModel.color.value = Color(colors.getDarkMutedColor(Color.Black.toArgb()))
                    miniPlayerViewModel.foreColor.value = Color(colors.getLightVibrantColor(Color.White.toArgb()))
                }
            },
            onCreateSegmentClicked = {
                pos, duration, name ->
                model.createSegment(pos,duration, name, context)
            }
        )
    } else {
        CircularProgressIndicator()
    }
}