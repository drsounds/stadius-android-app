package se.stadius.app.ui

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.*
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.IconButton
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
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.AppState
import se.stadius.app.R
import se.stadius.app.fragment.FullShowNodeFragment
import se.stadius.app.models.Season
import se.stadius.app.ui.component.*
import se.stadius.app.utils.colorFromHTML

@ExperimentalCoilApi
@ExperimentalAnimationApi
@Composable
fun ShowDetailsView(
    navController: NavController,
    show: FullShowNodeFragment,
    onRefreshClicked: () -> Unit
) {
    GenericView(
        color = colorFromHTML(show.showNodeFragment.genericNodeFragment.colorHex),
        height = 8f,
        imageUrl = show.showNodeFragment.genericNodeFragment.imageUrl,
        colorScheme = null,
        backgroundImageBlur = 30.dp
    ) {
        Row(
            modifier=Modifier.padding(13.dp)
        ) {
            IconButton(onClick = {
                onRefreshClicked()
            }) {

            }
        }
        Column(
            modifier = Modifier.padding(3.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            AnimatedComponent(0) {


                GenericHeader(
                    name = show.showNodeFragment.genericNodeFragment.name,
                    imageUrl = show.showNodeFragment.genericNodeFragment.imageUrl
                )
            }
            if (show.showNodeFragment.genericNodeFragment != null) {
                AnimatedComponent(0) {
                    Text(
                        show.showNodeFragment.genericNodeFragment.name!!,
                        modifier = Modifier.padding(13.dp),
                        fontSize=35.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            AnimatedComponent(0) {


                Text(
                    stringResource(R.string.description),
                    modifier = Modifier.padding(13.dp),
                    color = Color(1f, 1f, 1f, 0.5f)
                )
            }
                AnimatedComponent(0) {

                    SeasonListView(
                        navController,
                        url = show.url!!,
                        seasons = show.season,
                        episodes = season.episodes,
                        selectedSeasonId = selectedSeasonId,
                        onSeasonChange = { selectedSeasonId ->
                            onSeasonSelected(selectedSeasonId)
                        }
                    )
                }
            }
        }
    }
}