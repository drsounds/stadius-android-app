package se.stadius.app.features.episode


import se.stadius.app.ui.component.ShareButton
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import se.stadius.app.R
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import se.stadius.app.ui.component.*
import se.stadius.app.utils.navigateStadiusUri
import kotlin.time.ExperimentalTime

@ExperimentalTime
@SuppressLint("UnrememberedMutableState")
@Composable
fun EpisodeDetailsView(
    navController : NavController,
    episode : Episode,
    show: Show,
    position: Long = 0,
    color: Color,
    season: Season? = null,
    selectedSeasonId : String,
    onSeasonIdSelected: (String) -> Unit,
    isFavorite: Boolean = false,
    onPlayButtonClicked: (Episode, Long) -> Unit,
    onVibrantColorPaletteGenerated : (Palette?) -> Unit,
    onRefreshClicked: () -> Unit,
    onShareClicked: () -> Unit,
    onFavoriteEpisodeClick: () -> Unit
) {
    val context = LocalContext.current
    var imageUrl : String? = episode.imageUrl
    var headerImageUrl : String? = episode.headerImageUrl
    if (episode.isVideo) {
        headerImageUrl = imageUrl
        imageUrl = null
    }
    GenericView(
        color = color,
        height = 48f,
        headerImageUrl = headerImageUrl,
        imageUrl = imageUrl,
        colorScheme = null,
        onBackClicked = {
                        navController.popBackStack()
        },
        onShareClicked = {
            onShareClicked()
        },
        onVibrantColorPaletteGenerated = {
            colors ->
            onVibrantColorPaletteGenerated(colors)
        }
    ) {
        var label = stringResource(R.string.play)
        if (!episode.isPlayable) {
            label = stringResource(id = R.string.not_playable)
        }
        Column(
            modifier = Modifier.padding(13.dp)
        ) {
            //AnimatedComponent(0) {
            if (episode.isPlayable) {
                FilledButton(
                    label = label,
                    onClick = {
                        onPlayButtonClicked(episode, 0)
                    },
                    disabled = !episode.isPlayable,
                    modifier = Modifier.fillMaxWidth(1f)
                )
            } else if (episode.externalUrl != null && episode.externalUrl!!.isNotEmpty() || episode.enclosure?.externalUrl != null) {
                FilledButton(
                    label = "View (In external page)",
                    onClick = {
                        onPlayButtonClicked(episode, 0)
                    },
                    modifier = Modifier.fillMaxWidth(1f)
                )
            }
            //}
        }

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
                Row {
                    Text(
                        episode.name,
                        modifier = Modifier.padding(13.dp),
                        fontSize = 18.sp
                    )
                }
            //}


        //AnimatedComponent(0) {
            HtmlText(html = episode.description,
                color = contentColorFor(
                    backgroundColor = MaterialTheme.colors.surface.copy(0.8f)
                ),
                modifier = Modifier.padding(13.dp)
            )
        //}
        Row(
            modifier = Modifier.padding(13.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            //AnimatedComponent(0) {
                FavoriteButton(
                    isFavorite = isFavorite,
                    onClick = onFavoriteEpisodeClick,
                    modifier = Modifier.weight(1f)
                )
                ShareButton(
                    onClick = onShareClicked,
                    modifier = Modifier.weight(1f)
                )
            //}
        }
        //AnimatedComponent(0) {
            Row(modifier = Modifier.padding(13.dp)) {
                Column {
                    Text(
                        stringResource(R.string.published),
                        modifier = Modifier.padding(0.dp),
                        color = Color(1f, 1f, 1f, 0.4f)
                    )
                    DateDisplay(date = episode.published)
                }
            }
        //}
        val segments = episode.segments
        if (segments != null && segments.count() > 0) {
            Divider()
            Text("Segments", modifier=Modifier.padding(13.dp))
            for(segment in segments) {
                var foreColor = contentColorFor(MaterialTheme.colors.surface)
                if (position >= segment.position && position <= segment.position + segment.duration) {
                    foreColor = Color.Green


                }
                var currentPosition = position - segment.position
                SegmentRow(
                    navController = navController,
                    name = segment.name,
                    imageUrl = segment.imageUrl,
                    color = foreColor,
                    description = segment.description,
                    position = segment.position,
                    currentPosition = currentPosition,
                    duration = segment.duration,
                    id = segment.slug,
                    onClick = {
                            position ->

                    }
                )
            }
        }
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
            onSeasonChange = { sId ->
                onSeasonIdSelected(sId)
            }
        )
        Spacer(modifier = Modifier.height(100.dp))
    }
}