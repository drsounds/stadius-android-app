package se.stadius.app.ui.screen

import android.content.Intent
import android.net.Uri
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
import androidx.core.content.ContextCompat.startActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import kotlinx.coroutines.DelicateCoroutinesApi
import se.skyloft.app.features.player.VideoPlayerActivity
import se.stadius.app.features.episode.EpisodeDetailsViewModel
import se.stadius.app.features.player.PlayerViewModel
import se.stadius.app.ui.EpisodeDetailsView
import se.stadius.app.utils.PaletteViewModel
import java.util.*
import kotlin.time.ExperimentalTime

@ExperimentalTime
@DelicateCoroutinesApi
@ExperimentalCoilApi
@ExperimentalAnimationApi
@Composable
fun EpisodeDetailsScreen(
    navController: NavController,
    model : EpisodeDetailsViewModel = viewModel(),
    playerViewModel: PlayerViewModel = viewModel(),
    paletteViewModel : PaletteViewModel = viewModel()
) {
    val color by model.color.observeAsState()
    val episode by model.episode.observeAsState()
    val show by model.show.observeAsState()
    val status by model.status.observeAsState()
    val selectedSeasonId by model.selectedSeasonId.observeAsState()
    val isSaved by model.isSaved.observeAsState(false)
    val position by model.position.observeAsState(0)
    val season by model.season.observeAsState()
    val context = LocalContext.current
    if (episode != null) {
        if (status == 200) {
            if (episode != null && show != null) {
                EpisodeDetailsView(
                    navController,
                    season = season,
                    show = show!!,
                    episode = episode!!,
                    color = color!!,
                    position = position!!,
                    selectedSeasonId = selectedSeasonId!!,
                    isSaved = isSaved!!,
                    onSeasonIdSelected = { seasonId: String ->
                        model.loadSeasonById(seasonId, context)
                        model.selectedSeasonId.value = seasonId
                    },
                    onVibrantColorPaletteGenerated = {
                            colors : Palette? ->
                        if (colors != null) {
                            val c  = Color(colors.getLightMutedColor(Color.Transparent.value.toInt()))
                            model.colorize(c)

                        }
                    },
                    onRefreshClicked = {
                       model.loadEpisodeById(episode!!.id!!, true, context)
                    },
                    onPlayButtonClicked = { e, pos ->
                        if (e.enclosures.count() > 0) {
                            val enclosure = e.enclosures[0]
                            val enclosureUrl = enclosure!!.url!!
                            val contentType = enclosure!!.contentType!!

                            when {
                                contentType.startsWith("audio/") -> {

                                    playerViewModel.playTrack(enclosure, pos, e.segments, context)
                                    navController.navigate("player")
                                }
                                contentType.startsWith("video/") -> {
                                    val i = Intent(context, VideoPlayerActivity::class.java)
                                    i.data = Uri.parse("stadius:enclosure:" + enclosure.id)
                                    context.startActivity(i)

                                    playerViewModel.playTrack(enclosure, pos, e.segments, context)
                                    navController.navigate("video/" + enclosure.id)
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
                    onSaveEpisodeClick = {
                        model.saveEpisode(context)
                    }
                )
            } else {
                Box(modifier= Modifier.fillMaxSize(1f)) {
                    Text("Error")
                }
            }
        } else {
            Box(modifier= Modifier.fillMaxSize(1f)) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}
