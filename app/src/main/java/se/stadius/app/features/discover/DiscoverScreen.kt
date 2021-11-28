package se.stadius.app.features.discover

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.accompanist.pager.ExperimentalPagerApi
import se.stadius.app.playerViewModel


@ExperimentalPagerApi
@Composable
fun DiscoverScreen(
    navController: NavController,
    model: DiscoverViewModel = viewModel()
) {
    val context = LocalContext.current
    if (model.status.value == 200) {
        if (model.discover.value != null) {
            val discover = model.discover.value!!
            DiscoverView(
                navController,
                discover=discover,
                onPlayEpisode = {
                    episode ->
                    playerViewModel.playTrack(episode.enclosures.first(), context)
                }
            )
        }
    } else {
        Box(modifier= Modifier.fillMaxSize(1f)) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}