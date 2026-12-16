package se.stadius.app.features.show

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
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
import se.stadius.app.features.player.EpisodeMedia
import se.stadius.app.features.player.PlayerViewModel
import se.stadius.app.features.player.VideoPlayerActivity
import se.stadius.app.ui.component.GenericViewShimmer
import se.stadius.app.ui.component.LabelText
import java.util.*

@DelicateCoroutinesApi
@ExperimentalCoilApi
@Composable
fun ShowDetailsScreen(
    navController: NavController,
    model: ShowDetailsViewModel = viewModel(),
    playerViewModel : PlayerViewModel = viewModel()
) {
    val status by model.status.observeAsState()
    val show by model.show.observeAsState()
    val color by model.color.observeAsState()
    val selectedSeasonId by model.selectedSeasonId.observeAsState()
    val isFollowing by model.isFollowing.observeAsState(false)
    val season by model.season.observeAsState()
    val isLoading by model.isLoading.observeAsState()
    val context = LocalContext.current
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.Window)
    if (isLoading!!) {
        GenericViewShimmer(customsShimmer = shimmer)
    } else {
        if (status == 200) {
            if (show != null) {
                ShowDetailsView(
                    navController,
                    season = season,
                    show = show!!,
                    color = color!!,
                    selectedSeasonId = selectedSeasonId!!,
                    isFollowing = isFollowing!!,
                    onSeasonSelected = {
                            seasonId ->
                        Log.v("seasonId", seasonId)
                        model.selectedSeasonId.value = seasonId
                        model.loadSeasonById(seasonId, context)
                    },
                    onRefreshClicked = {
                        model.loadShowById(show!!.slug!!, true, context)
                   },
                    onPlayButtonClicked = {
                        if (model.season.value != null) {
                            if (model.season.value!!.episodes.count() > 0) {
                                EpisodeMedia.resolve(context, model.season.value!!.episodes.first()) { latestEpisode ->
                                if (latestEpisode.enclosures.count() > 0) {
                                    val enclosure = latestEpisode.enclosures[0]
                                    val enclosureUrl = enclosure.url
                                    val contentType = enclosure.contentType

                                    when {
                                        contentType.startsWith("audio/") -> {

                                            playerViewModel.playTrack(latestEpisode, 0, context)
                                          //  navController.navigate("player")
                                        }
                                        contentType.startsWith("video/") -> {
                                            val i = Intent(context, VideoPlayerActivity::class.java)
                                            i.data = Uri.parse("stadius:enclosure:" + enclosure.slug)
                                            context.startActivity(i)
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
                                }
                            }
                        }
                    },
                    onVibrantColorPaletteGenerated = {
                            colors : Palette? ->
                        if (colors != null) {
                            val c  = Color(colors.getLightMutedColor(Color.Transparent.value.toInt()))
                            model.colorize(c)

                        }
                    },
                    onFollowButtonClick = {
                        model.toggleFollow(context)
                    },
                    onShareClicked = {
                        model.startShare(context)
                    }
                )
            } else {
                Box(modifier= Modifier.fillMaxSize(1f)) {
                    LabelText(text = "An error occurred")
                }
            }
        }
    }
}