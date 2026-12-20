package se.stadius.app.features.episode


import se.stadius.app.features.vertical.VerticalsSection
import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import se.stadius.app.models.ViewAction
import se.stadius.app.themeViewModel
import se.stadius.app.ui.component.*
import se.stadius.app.utils.navigateStadiusUri
import se.stadius.app.utils.formatDuration
import se.stadius.app.utils.availabilityLabel
import se.stadius.app.features.manage_content.editContentRoute
import kotlin.time.ExperimentalTime

@ExperimentalTime
@SuppressLint("UnrememberedMutableState")
@Composable
fun EpisodeDetailsView(
    navController : NavController,
    episode : Episode,
    show: Show,
    position: Long = 0,
    // Where playback should resume from, per the watch history (0 = start).
    resumePosition: Long = 0,
    // Set when this episode is in the audio player: true while it plays (the button pauses), false while paused (resumes).
    audioPlaying: Boolean? = null,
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
    val fadeHeaderImage by themeViewModel.fadeHeaderImage.observeAsState(false)
    val imageBackgroundTint by themeViewModel.imageBackgroundTint.observeAsState(true)
    val headerImageParallax by themeViewModel.headerImageParallax.observeAsState(false)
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
        fadeHeaderImageBottom = fadeHeaderImage,
        imageBackgroundTint = imageBackgroundTint,
        headerImageParallax = headerImageParallax,
        onBackClicked = {
                        navController.popBackStack()
        },
        onShareClicked = {
            onShareClicked()
        },
        // The user's own episode or video (Space Play): edit its details, image and dates
        // from the three-dot menu at the top right.
        actions = listOfNotNull(
            episode.editUri?.let { editUri ->
                ViewAction(
                    name = stringResource(R.string.edit),
                    onCommand = { navController.navigate(editContentRoute(editUri)) },
                    showOnToolbar = false,
                    icon = painterResource(R.drawable.ic_edit)
                )
            }
        ),
        onVibrantColorPaletteGenerated = {
            colors ->
            onVibrantColorPaletteGenerated(colors)
        },
        imageOverlay = {
            WatchProgressBar(
                uri = episode.uri,
                modifier = Modifier.align(Alignment.BottomCenter),
                // Only the played part is drawn over the header image.
                trackColor = Color.Transparent
            )
        }
    ) {
        var label = stringResource(R.string.play)
        if (resumePosition > 0 || audioPlaying == false) {
            label = stringResource(R.string.resume)
        }
        if (audioPlaying == true) {
            label = stringResource(R.string.pause)
        }
        if (!episode.isPlayable) {
            label = stringResource(id = R.string.not_playable)
        }
        Column(
            modifier = Modifier.padding(13.dp)
        ) {
            AnimatedComponent(0) {
                // The share action already has an icon-only entry point at the
                // top right (GenericView's header), so this row only needs
                // play + save - no need to duplicate share here too.
                Column {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val unavailable = availabilityLabel(context, episode)
                        if (unavailable != null) {
                            // Upcoming or expired: shown, but not playable (the server gives it no stream either).
                            FilledButton(
                                label = unavailable,
                                onClick = {},
                                disabled = true,
                                modifier = Modifier.weight(1f)
                            )
                        } else if (episode.isPlayable) {
                            FilledButton(
                                label = label,
                                onClick = {
                                    onPlayButtonClicked(episode, resumePosition)
                                },
                                disabled = !episode.isPlayable,
                                modifier = Modifier.weight(1f)
                            )
                        } else if (episode.externalUrl != null && episode.externalUrl!!.isNotEmpty() || episode.enclosure?.externalUrl != null) {
                            FilledButton(
                                label = "View (In external page)",
                                onClick = {
                                    onPlayButtonClicked(episode, 0)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        FavoriteButton(
                            isFavorite = isFavorite,
                            onClick = onFavoriteEpisodeClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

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
                fontSize = 28.sp,
                maxLines = Int.MAX_VALUE,
                overflow = TextOverflow.Visible,
                fontWeight = FontWeight.ExtraBold
            )
        }


        AnimatedComponent(0) {
            Row {
                LabelText(
                    text = episode.name + " • " + formatDuration(episode.duration),
                    modifier = Modifier.padding(13.dp),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    overflow = TextOverflow.Visible
                )
            }
        }

        AnimatedComponent(0) {
            HtmlText(
                html = episode.description,
                color = getForegroundColor().copy(0.8f),
                modifier = Modifier.padding(13.dp)
            )
        }
        AnimatedComponent(0) {
            Row(modifier = Modifier.padding(13.dp)) {
                Column {
                    LabelText(
                        text = stringResource(R.string.published),
                        modifier = Modifier.padding(0.dp),
                        color = getForegroundColor().copy(0.8f)
                    )
                    DateDisplay(date = episode.published, color = getForegroundColor())
                    if (episode.show != null) {
                        val episodeShow = episode.show
                        if (episodeShow!!.publisher != null) {
                            val publisher = episodeShow.publisher
                            if (publisher != null) {
                                LabelText(
                                    text = publisher.name,
                                    color = getAccentColor(),
                                    modifier = Modifier.clickable {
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
                }
            }
        }
        val segments = episode.segments
        if (segments.isNotEmpty()) {
            Divider()
            LabelText(text = "Segments", modifier =Modifier.padding(13.dp))
            for(segment in segments) {
                var foreColor = contentColorFor(MaterialTheme.colorScheme.surface)
                if (position >= segment.position && position <= segment.position + segment.duration) {
                    foreColor = Color.Green


                }
                val currentPosition = position - segment.position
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
        // The episode's verticals: a grid of 9:16 tiles, newest first (Space Play).
        VerticalsSection(type = "episode", id = episode.id)
        var episodes : List<Episode> = mutableListOf()
        if (season != null) {
            episodes = season.episodes
        }
        SeasonListView(
            navController,
            url = show.url,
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