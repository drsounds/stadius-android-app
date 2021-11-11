package se.stadius.app.ui

import android.annotation.SuppressLint
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import java.util.Base64
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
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
import se.stadius.app.AppState
import se.stadius.app.R
import se.stadius.app.models.Episode
import se.stadius.app.models.Show
import se.stadius.app.ui.component.*
import se.stadius.app.ui.screen.EpisodeDetailsViewModel
import se.stadius.app.ui.screen.PlayerViewModel
import se.stadius.app.ui.screen.ShowDetailsViewModel
import se.stadius.app.utils.colorFromHTML
import se.stadius.app.utils.navigateStadiusUri
import java.util.Base64.getEncoder

@SuppressLint("UnrememberedMutableState")
@ExperimentalAnimationApi
@Composable
fun EpisodeDetailsView(
    navController: NavController,
    episode : Episode?,
    show: Show?,
    episodeDetailsViewModel: EpisodeDetailsViewModel,
    playerViewModel: PlayerViewModel
) {
    var selectedSeasonId by mutableStateOf(episodeDetailsViewModel.currentSeasonId.value)
    var color by mutableStateOf(playerViewModel.color.value)
    val context = LocalContext.current
    episodeDetailsViewModel.color.observe(LocalLifecycleOwner.current) {
            value -> color = value
        AppState.backgroundColor.value = value.copy(alpha = 0.3f)
    }
    episodeDetailsViewModel.currentSeasonId.observe(LocalLifecycleOwner.current) {
        ssid -> selectedSeasonId = ssid
    }
    if (episode != null) {
        if (episode!!.color != null) {
            color = colorFromHTML(episode!!.color!!)
        }
        GenericView(
            color = color!!,
            height = 8f,
            imageUrl = null,
            colorScheme = null,
            onVibrantColorPaletteGenerated = {
                colors ->
                if (colors != null) {
                    color = Color(colors.getDarkVibrantColor(color!!.value.toInt()))
                    AppState.backgroundColor.value = color
                }

            }
        ) {
            Column(
                modifier = Modifier.padding(3.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                AnimatedComponent(10) {
                    GenericHeader(
                        name = null,
                        imageUrl = episode.imageUrl,
                        onVibrantColorPaletteGenerated = { colors ->
                            if (colors != null) {
                                episodeDetailsViewModel.color.value = Color(colors.getDominantColor(color!!.value.toInt()))
                            }
                        }
                    )
                }
                Column(
                    modifier = Modifier.padding(13.dp)
                ) {
                    AnimatedComponent(40) {
                        Button(
                            onClick = {
                                if (episode.enclosures.count() > 0) {
                                    val enclosure = episode.enclosures[0]
                                    val enclosureUrl = enclosure!!.url!!
                                    val contentType = enclosure!!.contentType!!

                                    when {
                                        contentType.startsWith("audio/") -> {
                                            playerViewModel.playTrack(enclosure, context)
                                            navController.navigate("player")
                                        }
                                        enclosureUrl.endsWith(".json") -> {
                                            navController.navigate(
                                                "storylet/" + Base64.getEncoder()
                                                    .encodeToString(enclosureUrl.toByteArray())
                                            )

                                        }
                                        else -> {
                                            navController.navigate(
                                                "enclosure/" + Base64.getEncoder()
                                                    .encodeToString(enclosureUrl.toByteArray())
                                            )
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(1f)
                        ) {
                            Text(stringResource(R.string.play))
                        }
                    }
                }
                if (episode.name != null) {
                    AnimatedComponent(20) {
                        Text(
                            episode.name,
                            modifier = Modifier.padding(13.dp),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
                if (show != null) {
                    if (show!!.name != null) {
                        AnimatedComponent(30) {
                            Text(
                                show!!.name!!,
                                modifier = Modifier.padding(13.dp).clickable {
                                     navigateStadiusUri(
                                         navController,
                                         show!!.uri!!,
                                         context
                                     )
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                if (episode.description != null) {
                    AnimatedComponent(50) {
                        Text(
                            episode.description,
                            color = Color(1f, 1f, 1f, 0.5f),
                            modifier = Modifier.padding(13.dp)
                        )
                    }
                }
                AnimatedComponent(60) {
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

                if (show != null) {
                    SeasonListView(
                        navController,
                        url = show!!.url!!,
                        seasons = show!!.seasons,
                        selectedSeasonId = selectedSeasonId,
                        onSeasonChange = {
                            selectedSeasonId ->
                            episodeDetailsViewModel.currentSeasonId.value = selectedSeasonId
                        }
                    )
                }
            }
        }
    }
}