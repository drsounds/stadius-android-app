package se.stadius.app.features.playlist

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat.startActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import kotlinx.coroutines.DelicateCoroutinesApi
import se.stadius.app.features.player.VideoPlayerActivity
import se.stadius.app.features.episode.EpisodeDetailsViewModel
import se.stadius.app.features.episode.PlaylistViewModel
import se.stadius.app.features.player.PlayerViewModel
import se.stadius.app.features.playlist.PlaylistView
import se.stadius.app.utils.PaletteViewModel
import java.util.*
import kotlin.time.ExperimentalTime

@ExperimentalTime
@DelicateCoroutinesApi
@ExperimentalCoilApi
@ExperimentalAnimationApi
@Composable
fun PlaylistScreen(
    navController: NavController,
    model : PlaylistViewModel = viewModel(),
    playerViewModel: PlayerViewModel = viewModel()
) {
    val playlist by model.playlist.observeAsState()
    val isFavorite = false
    val context = LocalContext.current
    if (playlist != null) {
        PlaylistView(
            navController,
                playlist=playlist!!,
             onPlayButtonClicked = {

             },
            onVibrantColorPaletteGenerated = {
                palette ->
            },
            onFavoriteButtonClick = {
                model.savePlaylist(context)
            },
            onShareClicked = {
                model.startShare(context)
            },
            isFavorite = isFavorite
        )
    } else {
        Box(modifier= Modifier.fillMaxSize(1f)) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}
