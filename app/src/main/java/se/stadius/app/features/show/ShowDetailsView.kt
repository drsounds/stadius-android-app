package se.stadius.app.features.show

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import getAccentColor
import getForegroundColor
import se.stadius.app.R
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import se.stadius.app.themeViewModel
import se.stadius.app.ui.component.*
import se.stadius.app.utils.navigateStadiusUri
import se.stadius.app.features.manage_content.manageShowRoute
import se.stadius.app.features.vertical.VerticalsSection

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
    val fadeHeaderImage by themeViewModel.fadeHeaderImage.observeAsState(false)
    val imageBackgroundTint by themeViewModel.imageBackgroundTint.observeAsState(true)
    val headerImageParallax by themeViewModel.headerImageParallax.observeAsState(false)
    var imageUrl : String? = show.imageUrl
    var headerImageUrl: String? = show.headerImageUrl

    if (show.isVideo) {
        headerImageUrl = imageUrl
        imageUrl = null
    }
    GenericView(
        color = color,
        height = 8f,
        imageUrl = imageUrl,
        headerImageUrl = headerImageUrl,
        colorScheme = null,
        backgroundImageBlur = 30.dp,
        fadeHeaderImageBottom = fadeHeaderImage,
        imageBackgroundTint = imageBackgroundTint,
        headerImageParallax = headerImageParallax,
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

            /*AnimatedComponent(0) {


                GenericHeader(
                    name = show.name,
                    imageUrl = show.imageUrl
                )
            }*/

            /*AnimatedComponent(0) {
                PrimaryButton(
                    label = stringResource(R.string.play_latest),
                    onClick = {
                        onPlayButtonClicked()
                    },
                    modifier = Modifier.fillMaxWidth(1f).padding(13.dp)
                )
            } */
            AnimatedComponent(0) {
                LabelText(
                    text = show.name,
                    modifier = Modifier
                        .padding(13.dp)
                        .clickable {
                            navigateStadiusUri(
                                navController,
                                show.uri,
                                context
                            )
                        },
                    color = getForegroundColor(),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            if (show.publisher != null) {
                val publisher = show.publisher
                if (publisher != null) {
                    Row {
                        LabelText(
                            text = stringResource(R.string.show_from)
                        )
                        LabelText(
                            text = publisher.name,
                            color = getAccentColor(),
                            modifier = Modifier.padding(13.dp).clickable {
                                navigateStadiusUri(
                                    navController,
                                    publisher.uri,
                                    context
                                )
                            }
                        )
                    }
                }
            }

            AnimatedComponent(0) {
                HtmlText(html = show.description,
                    color = getForegroundColor().copy(0.8f),
                    modifier = Modifier.padding(13.dp)
                )
            }

            AnimatedComponent(0) {

                Row(
                    modifier = Modifier.padding(13.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnimatedComponent(0) {
                        FollowButton(
                            isFollowing = isFollowing,
                            onClick = onFollowButtonClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    AnimatedComponent(0) {
                        ShareButton(
                            onClick = onShareClicked,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // The user's own show (Space Play): manage it, its seasons and episodes.
            show.editUri?.let { editUri ->
                AnimatedComponent(0) {
                    BorderedButton(
                        label = stringResource(R.string.manage_show),
                        onClick = { navController.navigate(manageShowRoute(editUri.substringAfterLast(':'))) },
                        modifier = Modifier.padding(horizontal = 13.dp).fillMaxWidth()
                    )
                }
            }

            AnimatedComponent(0) {
                var episodes : List<Episode> = mutableListOf()
                if (season != null) {
                    episodes = season.episodes
                }
                SeasonListView(
                    navController,
                    url = show.url,
                    isVideo = show.isVideo,
                    seasons = show.seasons,
                    episodes = episodes,
                    selectedSeasonId = selectedSeasonId,
                    onSeasonChange = { selectedSeasonId ->
                        onSeasonSelected(selectedSeasonId)
                    }
                )
            }
            // The show's verticals: a grid of 9:16 tiles, newest first (Space Play).
            VerticalsSection(type = "show", id = show.id)
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}