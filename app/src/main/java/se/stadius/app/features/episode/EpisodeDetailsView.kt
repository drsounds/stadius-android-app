package se.stadius.app.features.episode


import se.stadius.app.ui.component.ShareButton
import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.debugInspectorInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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
import se.stadius.app.ui.component.*
import se.stadius.app.utils.navigateStadiusUri
import kotlin.time.ExperimentalTime

@Suppress("UnnecessaryComposedModifier")
fun Modifier.topRectBorder(width: Dp = Dp.Hairline, brush: Brush = SolidColor(Color.Black)): Modifier = composed(
    factory = {
        this.then(
            Modifier.drawWithCache {
                onDrawWithContent {
                    drawContent()
                    drawLine(brush, Offset(width.value, 0f), Offset(size.width - width.value, 0f))
                }
            }
        )
    },
    inspectorInfo = debugInspectorInfo {
        name = "border"
        properties["width"] = width
        if (brush is SolidColor) {
            properties["color"] = brush.value
            value = brush.value
        } else {
            properties["brush"] = brush
        }
        properties["shape"] = RectangleShape
    }
)

@Suppress("UnnecessaryComposedModifier")
fun Modifier.bottomRectBorder(width: Dp = Dp.Hairline, brush: Brush = SolidColor(Color.Black)): Modifier = composed(
    factory = {
        this.then(
            Modifier.drawWithCache {
                onDrawWithContent {
                    drawContent()
                    drawLine(brush, Offset(width.value, size.height), Offset(size.width - width.value, size.height))
                }
            }
        )
    },
    inspectorInfo = debugInspectorInfo {
        name = "border"
        properties["width"] = width
        if (brush is SolidColor) {
            properties["color"] = brush.value
            value = brush.value
        } else {
            properties["brush"] = brush
        }
        properties["shape"] = RectangleShape
    }
)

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
    if (episode.isVideo || true) {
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
        onImageVibrantColorPaletteGenerated = {
            colors ->
            onVibrantColorPaletteGenerated(colors)
        }
    ) {
        var label = stringResource(R.string.play)
        if (!episode.isPlayable) {
            label = stringResource(id = R.string.not_playable)
        }
        Column(
            modifier = Modifier
                //.bottomRectBorder(1.dp, SolidColor(Color(0.5f, 0.5f, 0.5f, 0.5f)))
                .padding(13.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                if (episode.isPlayable) {
                    FilledButton(
                        label = label,
                        onClick = {
                            onPlayButtonClicked(episode, 0)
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
                    isFavorite = episode.isFavorite,
                    onClick = onFavoriteEpisodeClick
                )
            }
        }


        AnimatedComponent(0) {
            Row {
                LabelText(
                    text = episode.name,
                    modifier = Modifier.padding(13.dp),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    overflow = TextOverflow.Visible
                )
            }
        }

        AnimatedComponent(0) {
            LabelText(
                text = show.name,
                //color = getAccentColor(),
                modifier = Modifier
                    .padding(13.dp)
                    .alpha(1.0f)
                    .clickable {
                        navigateStadiusUri(
                            navController,
                            show.uri,
                            context
                        )
                    },
                fontSize = 15.sp,
                overflow = TextOverflow.Visible,
                fontWeight = FontWeight.Normal
            )
        }

        AnimatedComponent(0) {
            HtmlText(
                html = episode.description,
                color = getForegroundColor().copy(0.8f),
                modifier = Modifier.padding(13.dp)
            )
        }
        /*AnimatedComponent(0) {
            Row(
                modifier = Modifier.padding(13.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FavoriteButton(
                    isFavorite = isFavorite,
                    onClick = onFavoriteEpisodeClick,
                    modifier = Modifier.weight(1f)
                )
                ShareButton(
                    onClick = onShareClicked,
                    modifier = Modifier.weight(1f)
                )
            }
        }*/
        AnimatedComponent(0) {
            Row(modifier = Modifier.padding(13.dp)) {
                Column {
                    LabelText(
                        text = stringResource(R.string.published).uppercase(),
                        modifier = Modifier.padding(0.dp),
                        color = getForegroundColor().copy(1f)
                    )
                    DateDisplay(date = episode.published, color = getForegroundColor().copy(0.8f))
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