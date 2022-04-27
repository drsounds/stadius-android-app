package se.stadius.app.features.show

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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import kotlinx.coroutines.DelicateCoroutinesApi
import se.stadius.app.ui.ShowDetailsView

@DelicateCoroutinesApi
@ExperimentalCoilApi
@ExperimentalAnimationApi
@Composable
fun ShowDetailsScreen(
    navController: NavController,
    model: ShowDetailsViewModel = viewModel()
) {
    val status by model.status.observeAsState()
    val show by model.show.observeAsState()
    val color by model.color.observeAsState()
    val selectedSeasonId by model.selectedSeasonId.observeAsState()
    val isSaved by model.isSaved.observeAsState(false)
    val season by model.season.observeAsState()
    val context = LocalContext.current
    if (status == 200) {
        if (show != null) {
            ShowDetailsView(
                navController,
                season = season,
                show = show!!,
                color = color!!,
                selectedSeasonId = selectedSeasonId!!,
                isSaved = isSaved!!,
                onSeasonSelected = {
                        seasonId ->
                    model.selectedSeasonId.value = seasonId
                    model.loadSeasonById(seasonId, context)
                },
                onRefreshClicked = {
                    model.loadShowById(show!!.id, true, context)
                },
                onVibrantColorPaletteGenerated = {
                        colors : Palette? ->
                    if (colors != null) {
                        val c  = Color(colors.getLightMutedColor(Color.Transparent.value.toInt()))
                        model.colorize(c)

                    }
                },
            )
        } else {
            Box(modifier= Modifier.fillMaxSize(1f)) {
                Text("An error occurred")
            }
        }
    } else {
        Box(modifier= Modifier.fillMaxSize(1f)) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}