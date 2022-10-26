package se.stadius.app.features.segment

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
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
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import kotlinx.coroutines.DelicateCoroutinesApi
import se.stadius.app.features.player.VideoPlayerActivity
import se.stadius.app.features.player.PlayerViewModel
import se.stadius.app.ui.component.GenericViewShimmer
import se.stadius.app.ui.component.LabelText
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
    val status by model.status.observeAsState()
    val selectedSeasonId by model.selectedSeasonId.observeAsState()
    val isFavorite by model.isFavorite.observeAsState(false)
    val position by model.position.observeAsState(0)
    val isLoading by model.isLoading.observeAsState(false)
    val context = LocalContext.current
    if (isLoading!!) {
        Box(modifier= Modifier.fillMaxSize(1f)) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.Window)
    if (segment != null) {
        if (status == 200) {
            SegmentDetailsView(
                navController,
                segment = segment!!,
                color = color,
                position = position!!,
                selectedSeasonId = selectedSeasonId!!,
                isFavorite = isFavorite!!,
                onSeasonIdSelected = { seasonId: String ->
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
                    if (e.enclosures.isNotEmpty()) {
                        val enclosure = e.enclosures[0]
                        val enclosureUrl = enclosure.url
                        val contentType = enclosure.contentType
                        if (enclosure.isPlayable) {
                            when {
                                contentType.startsWith("audio/") -> {

                                    playerViewModel.playTrack(e, e.position, context)
                                    //navController.navigate("player")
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
                        } else {
                            if (e.externalUrl != null) {
                                val i = Intent(Intent.ACTION_VIEW)
                                i.setData(Uri.parse(e.externalUrl))
                                context.startActivity(i)
                            } else if (enclosure.externalUrl != null) {
                                val i = Intent(Intent.ACTION_VIEW)
                                i.setData(Uri.parse(enclosure.externalUrl))
                                context.startActivity(i)
                            }
                        }
                    }
                },
                onFavoriteButtonClick = {
                    model.toggleFavorite(context)
                },
                onShareClicked = {
                    model.startShare(context)
                }
            )
        }
        Box(modifier= Modifier.fillMaxSize(1f)) {
            LabelText(text = "Error")
        }
    } else {
        GenericViewShimmer(customsShimmer = shimmer)
    }
}
