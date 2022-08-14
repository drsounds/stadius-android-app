package se.stadius.app.ui

import android.annotation.SuppressLint
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import java.util.Base64
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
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
import se.stadius.app.models.Node
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import se.stadius.app.ui.component.*
import se.stadius.app.utils.navigateStadiusUri
import kotlin.time.ExperimentalTime

@ExperimentalTime
@ExperimentalCoilApi
@SuppressLint("UnrememberedMutableState")
@ExperimentalAnimationApi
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
    onPlayButtonClicked: (Episode, Long) -> Unit,
    onVibrantColorPaletteGenerated : (Palette?) -> Unit,
    onRefreshClicked: () -> Unit,
    onToggleSaveClicked: () -> Unit
) {
    val context = LocalContext.current
    GenericView(
        color = color,
        height = 48f,
        imageUrl = null,
        colorScheme = null,
        onVibrantColorPaletteGenerated = {
            colors ->
            onVibrantColorPaletteGenerated(colors)
        }
    ) {
        Row(
            modifier=Modifier.height(80.dp)
        ) {
            IconButton(
                onClick = {
                    onRefreshClicked()
                },
                modifier=Modifier.padding(13.dp)
            ) {

                if (show.isSaved) {
                    Icon(
                        painter= painterResource(R.drawable.ic_refresh),
                        "refresh",
                        modifier = Modifier.size(128.dp)
                    )
                }
            }
            IconButton(
                onClick = {
                    onToggleSaveClicked()
                },
                modifier=Modifier.padding(13.dp)
            ) {

                if (show.isSaved) {
                    Icon(
                        painter= painterResource(R.drawable.ic_heart_fill),
                        "heart_fill",
                        modifier = Modifier.size(128.dp)
                    )
                } else {
                    Icon(
                        painter= painterResource(R.drawable.ic_heart),
                        "heart_fill",
                        modifier = Modifier.size(128.dp)
                    )
                }
            }
        }
        Column(
            modifier = Modifier.padding(3.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            AnimatedComponent(0) {
                GenericHeader(
                    name = null,
                    imageUrl = episode.imageUrl,
                    onVibrantColorPaletteGenerated = { colors ->
                        onVibrantColorPaletteGenerated(colors)
                    }
                )
            }

<<<<<<< HEAD
            Column(
                modifier = Modifier.padding(13.dp)
            ) {
                AnimatedComponent(0) {
                    PrimaryButton(
                        label = stringResource(R.string.play),
                        onClick = {
                            onPlayButtonClicked(episode, 0)
                        },

                        modifier = Modifier.fillMaxWidth(1f)
                    )
                }
            }

            if (episode.name != null) {
                AnimatedComponent(0) {
                    Row {
                        Text(
                            episode.name!!,
                            modifier = Modifier.padding(13.dp),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            if (show.name != null) {
                AnimatedComponent(0) {
=======
            AnimatedComponent(0) {
                Row {
>>>>>>> 4f0a7d0c4cfa564ab1471e4ffe6ab47d2c765429
                    Text(
                        episode.name,
                        modifier = Modifier.padding(13.dp),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

<<<<<<< HEAD

            if (episode.description != null) {
                AnimatedComponent(0) {
                    HtmlText(html = episode.description!!,
                        color = Color(1f, 1f, 1f, 0.9f),
                        modifier = Modifier.padding(13.dp)
                    )
                }
=======
            AnimatedComponent(0) {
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
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Column(
                modifier = Modifier.padding(13.dp)
            ) {
                AnimatedComponent(0) {
                   PrimaryButton(
                        label = stringResource(R.string.play),
                        onClick = {
                            onPlayButtonClicked(episode, 0)
                        },

                        modifier = Modifier.fillMaxWidth(1f)
                    )
                }
            }
            AnimatedComponent(0) {
                HtmlText(html = episode.description,
                    color = Color(1f, 1f, 1f, 0.9f),
                    modifier = Modifier.padding(13.dp)
                )
>>>>>>> 4f0a7d0c4cfa564ab1471e4ffe6ab47d2c765429
            }
            AnimatedComponent(0) {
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
            }
            val segments = episode.segments
            if (segments.count() > 0) {
                Divider()
                Text("Segments", modifier=Modifier.padding(13.dp))
                for(segment in segments) {
                    var foreColor = Color.White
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
                        id = segment.id,
                        onClick = {
                            position ->

                        }
                    )
                }
            }

            if (season != null) {
                SeasonListView(
                    navController,
                    url = show.url!!,
                    seasons = show.seasons,
                    episodes = season.episodes,
                    selectedSeasonId = selectedSeasonId,
                    onSeasonChange = { sId ->
                        onSeasonIdSelected(sId)
                    }
                )
            }
        }
    }
}