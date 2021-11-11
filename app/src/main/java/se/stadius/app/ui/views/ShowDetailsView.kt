package se.stadius.app.ui

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.*
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import se.stadius.app.AppState
import se.stadius.app.R
import se.stadius.app.models.Show
import se.stadius.app.ui.component.*
import se.stadius.app.ui.screen.ShowDetailsViewModel
import se.stadius.app.utils.colorFromHTML

@ExperimentalAnimationApi
@Composable
fun ShowDetailsView(navController: NavController, showDetailsViewModel: ShowDetailsViewModel) {
    val show = showDetailsViewModel.show
    var color by remember { mutableStateOf(showDetailsViewModel.color.value)}
    var currentSeasonId by remember { mutableStateOf(showDetailsViewModel.currentSeasonId.value)}
    showDetailsViewModel.color.observe(LocalLifecycleOwner.current) { c ->
        color = c
          AppState.backgroundColor.value = c.copy(alpha = 0.13f)

    }
    showDetailsViewModel.currentSeasonId.observe(LocalLifecycleOwner.current) {
        csid -> currentSeasonId = csid
    }
    if (show != null) {
        if (show.color != null) {
        //    color = colorFromHTML(show.color!!)
        }
        GenericView(
            color = color!!,
            height = 8f,
            imageUrl = show.imageUrl,
            colorScheme = null,
            onVibrantColorPaletteGenerated = { colors ->
                if (colors != null) {
                    showDetailsViewModel.color.value = Color(colors.getDominantColor(color!!.value.toInt()))
                }
            }
        ) {
            Column(
                modifier = Modifier.padding(3.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                AnimatedComponent(10) {


                    GenericHeader(
                        name = show.name,
                        imageUrl = null
                    )
                }
                if (show.name != null) {
                    AnimatedComponent(20) {


                        Text(
                            show.name,
                            modifier = Modifier.padding(13.dp),
                            fontSize=35.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                AnimatedComponent(20) {


                    Text(
                        stringResource(R.string.description),
                        modifier = Modifier.padding(13.dp),
                        color = Color(1f, 1f, 1f, 0.5f)
                    )
                }
                AnimatedComponent(30) {


                    SeasonListView(
                        navController,
                        url = show.url!!,
                        seasons = show.seasons,
                        selectedSeasonId = currentSeasonId,
                        onSeasonChange = {
                                selectedSeasonId ->
                            showDetailsViewModel.currentSeasonId.value = selectedSeasonId
                        }
                    )

                }
            }
        }
    }
}