package se.stadius.app.features.podcast

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.google.accompanist.pager.ExperimentalPagerApi
import se.stadius.app.features.discover.DiscoverView
import se.stadius.app.models.Discover
import se.stadius.app.models.Episode
import se.stadius.app.models.Show

@ExperimentalPagerApi
@Composable
fun PodcastView(
    navController: NavController,
    onPlayEpisode: (Episode) -> Unit,
    show : Show
) {
    DiscoverView(
        navController,
        discover=Discover(
            episodes=show.episodes
        ),
        onPlayEpisode = onPlayEpisode
    )
}