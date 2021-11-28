package se.stadius.app.features.podcast

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.google.accompanist.pager.ExperimentalPagerApi
import kotlinx.coroutines.InternalCoroutinesApi
import se.stadius.app.features.discover.DiscoverView
import se.stadius.app.models.Discover
import se.stadius.app.models.Episode
import se.stadius.app.models.Show
import se.stadius.app.playerViewModel

@InternalCoroutinesApi
@ExperimentalPagerApi
@Composable
fun PodcastView(
    navController: NavController,
    onPageChanged: (Int, Episode) -> Unit,
    show : Show,
    playbackState: Int,
    onClick: () -> Unit
) {
    DiscoverView(
        navController,
        discover=Discover(
            episodes=show.episodes
        ),
        onPageChanged = onPageChanged,
        onTogglePlayPause = {
            playerViewModel.togglePlayPause()
        },
        onClick = {
            playerViewModel.togglePlayPause()
        },
        playbackState = playbackState
    )
}