package se.stadius.app.features.podcast

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.accompanist.pager.ExperimentalPagerApi
import se.stadius.app.features.show.ShowDetailsViewModel
import se.stadius.app.playerViewModel

@ExperimentalPagerApi
@Composable
fun PodcastPage(
    navController: NavController,
    model: ShowDetailsViewModel = viewModel(),
) {
    val context = LocalContext.current
    if (model.status.value == 200) {
        if (model.show.value != null) {
            val show = model.show.value!!
            PodcastView(
                navController = navController,
                show=show,
                onPlayEpisode = {
                    episode ->
                    playerViewModel.playTrack(episode.enclosures.first(), context)
                }
            )
        }
    }
}