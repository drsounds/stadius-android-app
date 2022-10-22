package se.stadius.app.features.show

import se.stadius.app.ui.component.ShareButton
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.AppState
import se.stadius.app.R
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import se.stadius.app.ui.component.*
import se.stadius.app.utils.colorFromHTML
import se.stadius.app.utils.navigateStadiusUri

@Composable
fun ShowDetailsView(
    navController: NavController,
    show: Show,
    color: Color,
    selectedSeasonId: String,
    season: Season? = null,
    isFollowing: Boolean = false,
    onFollowButtonClick: () -> Unit,
    onRefreshClicked: () -> Unit,
    onVibrantColorPaletteGenerated : (Palette?) -> Unit,
    onSeasonSelected : (String) -> Unit,
    onPlayButtonClicked: () -> Unit,
    onShareClicked: () -> Unit
) {
    val context = LocalContext.current
    GenericView(
        color = color,
        height = 8f,
        imageUrl = show.imageUrl,
        colorScheme = null,
        backgroundImageBlur = 30.dp,
        onVibrantColorPaletteGenerated = {
            palette ->
            onVibrantColorPaletteGenerated(palette)
        },
        onBackClicked = {
            navController.popBackStack()
        },
        onShareClicked = {
            onShareClicked()
        }
    ) {

        Column(
            modifier = Modifier.padding(3.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {

            /*//AnimatedComponent(0) {


                GenericHeader(
                    name = show.name,
                    imageUrl = show.imageUrl
                )
            //}*/

            //AnimatedComponent(0) {
                PrimaryButton(
                    label = stringResource(R.string.play_latest),
                    onClick = {
                        onPlayButtonClicked()
                    },
                    modifier = Modifier.fillMaxWidth(1f).padding(13.dp)
                )
            //}

            //AnimatedComponent(0) {
                Text(
                    show.name,
                    modifier = Modifier
                        .padding(13.dp)
                        .clickable {
                            navigateStadiusUri(
                                navController,
                                show.uri!!,
                                context
                            )
                        },
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            //}

            //AnimatedComponent(0) {
                if (show.description != null) {
                    Text(
                        show.description!!,
                        color = Color(1f, 1f, 1f, 0.8f),
                        modifier = Modifier.padding(13.dp)
                    )
                }
            //}

            //AnimatedComponent(0) {
            if (show.slug != null) {

                Row(
                    modifier = Modifier.padding(13.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    //AnimatedComponent(0) {
                    FollowButton(
                        isFollowing = isFollowing,
                        onClick = onFollowButtonClick,
                        modifier = Modifier.weight(1f)
                    )
                    ShareButton(
                        onClick = onShareClicked,
                        modifier = Modifier.weight(1f)
                    )
                    //}
                }
            }
            //}
            //AnimatedComponent(0) {
            var episodes : List<Episode> = mutableListOf()
            if (season != null) {
                episodes = season.episodes
            }
            SeasonListView(
                navController,
                url = show.url!!,
                seasons = show.seasons,
                episodes = episodes,
                selectedSeasonId = selectedSeasonId,
                onSeasonChange = { selectedSeasonId ->
                    onSeasonSelected(selectedSeasonId)
                }
            )
            //}
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}