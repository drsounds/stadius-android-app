package se.stadius.app.features.playlist

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import kotlinx.coroutines.DelicateCoroutinesApi
import se.stadius.app.features.episode.PlaylistViewModel
import se.stadius.app.features.player.PlayerViewModel
import se.stadius.app.ui.component.GenericViewShimmer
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
    val status by model.status.observeAsState()
    val isFavorite by model.isFavorite.observeAsState()
    val context = LocalContext.current
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.Window)
    if (status == 200) {
        if (playlist != null) {
            PlaylistView(
                navController,
                playlist = playlist!!,
                isFavorite = isFavorite!!,
                onPlayButtonClicked = {

                },
                onVibrantColorPaletteGenerated = { palette ->
                },
                onFavoriteButtonClick = {
                    model.toggleFavorite(context)
                },
                onShareClicked = {
                    model.startShare(context)
                }
            )
        } else {

        }
    } else if (status == 500) {
    } else {
        GenericViewShimmer(customsShimmer = shimmer)
    }
}
