package se.stadius.app.features.segment

import android.content.Intent
import android.net.Uri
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import kotlinx.coroutines.DelicateCoroutinesApi
import se.stadius.app.features.player.VideoPlayerActivity
import se.stadius.app.features.player.PlayerViewModel
import se.stadius.app.utils.PaletteViewModel
import java.util.*
import kotlin.time.ExperimentalTime

@ExperimentalTime
@DelicateCoroutinesApi
@ExperimentalCoilApi
@Composable
fun SegmentDetailsScreen(
    navController: NavController,
    model : SegmentDetailsViewModel = viewModel(),
    playerViewModel: PlayerViewModel = viewModel(),
    paletteViewModel : PaletteViewModel = viewModel()
) {
    val color by model.color.observeAsState()
    val segment by model.segment.observeAsState()
    val show by model.show.observeAsState()
    val status by model.status.observeAsState()
    val selectedSeasonId by model.selectedSeasonId.observeAsState()
    val isSaved by model.isSaved.observeAsState(false)
    val position by model.position.observeAsState(0)
    val season by model.season.observeAsState()
    val isLoading by model.isLoading.observeAsState(false)
    val context = LocalContext.current
    if (isLoading!!) {
        Box(modifier= Modifier.fillMaxSize(1f)) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
    if (segment != null) {
        if (status == 200) {
            if (show != null) {
                SegmentDetailsView(
                    navController,
                    season = season,
                    segment = segment!!,
                    color = color!!,
                    position = position!!,
                    selectedSeasonId = selectedSeasonId!!,
                    isSaved = isSaved!!,
                    onSeasonIdSelected = { seasonId: String ->
                        model.loadSeasonById(seasonId, context)
                    },
                    onVibrantColorPaletteGenerated = {
                            colors : Palette? ->
                        if (colors != null) {
                            val c  = Color(colors.getLightMutedColor(Color.Transparent.value.toInt()))
                            model.colorize(c)

                        }
                    },
                    onRefreshClicked = {
                        if (segment!!.slug != null) {
                            model.loadSegmentById(segment!!.slug!!, true, context)
                        }
                    },
                    onPlayButtonClicked = { e, pos ->
                        if (e.enclosures.count() > 0) {
                            val enclosure = e.enclosures[0]
                            val enclosureUrl = enclosure.url!!
                            val contentType = enclosure.contentType

                            when {
                                contentType.startsWith("audio/") -> {

                                    playerViewModel.playTrack(e, pos, context)
                                    navController.navigate("player")
                                }
                                contentType.startsWith("video/") -> {
                                    val i = Intent(context, VideoPlayerActivity::class.java)
                                    if (enclosure.slug != null) {
                                        i.data = Uri.parse("skyloft:enclosure:" + enclosure.slug!!)
                                        context.startActivity(i)
                                    }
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
                    onSaveSegmentClick = {
                        model.saveSegment(context)
                    }
                )
            } else {
                Box(modifier= Modifier.fillMaxSize(1f)) {
                    Text("Error")
                }
            }
        }
    }
}
