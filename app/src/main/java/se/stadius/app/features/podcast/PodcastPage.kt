package se.stadius.app.features.podcast

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.accompanist.pager.ExperimentalPagerApi
import kotlinx.coroutines.InternalCoroutinesApi
import se.stadius.app.features.show.ShowDetailsViewModel
import se.stadius.app.playerViewModel

@InternalCoroutinesApi
@ExperimentalPagerApi
@Composable
fun PodcastPage(
    navController: NavController,
    model: ShowDetailsViewModel = viewModel(),
) {
    val context = LocalContext.current
    val playbackState by playerViewModel.playbackState.observeAsState(0)
    if (model.status.value == 200) {
        if (model.show.value != null) {
            val show = model.show.value!!
            PodcastView(
                navController = navController,
                show=show,
                onPageChanged = {
                    index, episode ->
                    playerViewModel.playTrack(episode.enclosures.first(), context, 0)
                },
                onClick = {
                    playerViewModel.togglePlayPause()
                },
                playbackState = playbackState
            )
        }
    }
}