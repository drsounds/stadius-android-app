package se.stadius.app.features.discover

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.accompanist.pager.ExperimentalPagerApi
import kotlinx.coroutines.InternalCoroutinesApi
import se.stadius.app.discoverViewModel
import se.stadius.app.playerViewModel


@InternalCoroutinesApi
@ExperimentalPagerApi
@Composable
fun DiscoverScreen(
    navController: NavController,
    model : DiscoverViewModel = viewModel()
) {
    val context = LocalContext.current
    val status by model.status.observeAsState(100)
    val discover by model.discover.observeAsState(null)
    val playbackState by playerViewModel.playbackState.observeAsState(100)

    if (status == 200) {
        if (discover != null) {
            DiscoverView(
                navController,
                discover=discover!!,
                onPageChanged = {
                        index, episode ->
                    playerViewModel.playTrack(
                        episode.enclosures.first(),
                        context,
                        (episode.enclosures.first().duration.toFloat() * 0.0050f).toLong()
                    )
                },
                onTogglePlayPause = {
                    playerViewModel.togglePlayPause()
                },
                onClick = {
                    playerViewModel.togglePlayPause()
                },
                playbackState = playbackState
            )
        }
    } else {
        Box(modifier= Modifier.fillMaxSize(1f)) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}