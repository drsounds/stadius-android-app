package se.stadius.app.features.release

import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import kotlinx.coroutines.DelicateCoroutinesApi
import se.stadius.app.features.player.PlayerViewModel
import se.stadius.app.ui.component.GenericViewShimmer
import se.stadius.app.utils.PaletteViewModel
import java.util.*
import kotlin.time.ExperimentalTime

@ExperimentalTime
@DelicateCoroutinesApi
@ExperimentalCoilApi
@Composable
fun ReleaseDetailsScreen(
    navController: NavController,
    model : ReleaseDetailsViewModel = viewModel(),
    playerViewModel: PlayerViewModel = viewModel(),
    paletteViewModel : PaletteViewModel = viewModel()
) {
    val color by model.color.observeAsState()
    val release by model.release.observeAsState()
    val status by model.status.observeAsState()
    val selectedSeasonId by model.selectedSeasonId.observeAsState()
    val isFavorite by model.isFavorite.observeAsState(false)
    val position by model.position.observeAsState(0)
    val context = LocalContext.current

    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.Window)
    if (status == 200) {
        if (release != null) {
            ReleaseDetailsView(
                navController,
                release = release!!,
                color = color!!,
                position = position!!,
                isFavorite = isFavorite!!,
                onVibrantColorPaletteGenerated = {
                        colors : Palette? ->
                    if (colors != null) {
                        val c  = Color(colors.getLightMutedColor(Color.Transparent.value.toInt()))
                        model.colorize(c)

                    }
                },
                onRefreshClicked = {
                    model.loadReleaseById(release!!.slug, true, context)

                },
                onPlayButtonClicked = { e, pos ->

                },
                onFavoriteReleaseClick = {
                    model.toggleFavorite(context)
                },
                onShareClicked = {
                    model.startShare(context)
                }
            )
        } else {
            Text("An error occurred when loading the Release")
        }
    } else {
        GenericViewShimmer(customsShimmer = shimmer)
    }
}
