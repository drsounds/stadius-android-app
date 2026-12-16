package se.stadius.app.features.episode

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import se.stadius.app.models.WatchHistoryEntry
import se.stadius.app.service.StadiusServices
import android.media.session.PlaybackState
import se.stadius.app.features.player.EpisodeMedia
import se.stadius.app.features.player.VideoPlayerActivity
import se.stadius.app.features.player.PlayerViewModel
import se.stadius.app.ui.component.GenericViewShimmer
import se.stadius.app.ui.component.LabelText
import java.util.*
import kotlin.time.ExperimentalTime

@ExperimentalTime
@DelicateCoroutinesApi
@ExperimentalCoilApi
@Composable
fun EpisodeDetailsScreen(
    navController: NavController,
    model : EpisodeDetailsViewModel = viewModel(),
    playerViewModel: PlayerViewModel = viewModel()
) {
    val color by model.color.observeAsState()
    val episode by model.episode.observeAsState()
    val show by model.show.observeAsState()
    val status by model.status.observeAsState()
    val selectedSeasonId by model.selectedSeasonId.observeAsState()
    val isFavorite by model.isFavorite.observeAsState(false)
    val isLoading by model.isLoading.observeAsState()
    val position by model.position.observeAsState(0)
    val season by model.season.observeAsState()
    val context = LocalContext.current
    val historyFlow = remember(episode?.uri) {
        episode?.uri?.let { StadiusServices.library(context).observeWatchHistory(it) } ?: flowOf<WatchHistoryEntry?>(null)
    }
    val historyEntry by historyFlow.collectAsState(initial = null)
    // When this episode is the one in the audio player, its button pauses and resumes it there.
    val playerItem by playerViewModel.playerItem.observeAsState()
    val audioState by playerViewModel.playbackState.observeAsState()
    val isCurrentAudio = episode != null && playerItem?.playable?.uri == episode!!.uri

    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.Window)
    if (isLoading!!) {
        GenericViewShimmer(customsShimmer = shimmer)
    } else {
        if (episode != null && show != null) {
            EpisodeDetailsView(
                navController,
                season = season,
                show = show!!,
                episode = episode!!,
                color = color!!,
                position = position!!,
                resumePosition = historyEntry?.resumePosition ?: 0,
                audioPlaying = if (isCurrentAudio) audioState == PlaybackState.STATE_PLAYING else null,
                selectedSeasonId = selectedSeasonId!!,
                isFavorite = isFavorite!!,
                onSeasonIdSelected = { seasonId: String ->
                    model.loadSeasonById(seasonId, context)
                    model.selectedSeasonId.value = seasonId
                },
                onVibrantColorPaletteGenerated = { colors: Palette? ->
                    if (colors != null) {
                        val c = Color(colors.getLightMutedColor(Color.Transparent.value.toInt()))
                        model.colorize(c)

                    }
                },
                onRefreshClicked = {
                    model.loadEpisodeById(episode!!.slug, context)

                },
                onPlayButtonClicked = { clicked, pos ->
                    if (playerViewModel.isCurrent(clicked.uri)) {
                        playerViewModel.togglePlayPause()
                    } else EpisodeMedia.resolve(context, clicked) { e ->
                    if (e.enclosures.isNotEmpty()) {
                        val enclosure = e.enclosures[0]
                        val enclosureUrl = enclosure.url
                        val contentType = enclosure.contentType
                        if (enclosure.isPlayable) {
                            when {
                                contentType.startsWith("audio/") -> {

                                    playerViewModel.playTrack(e, pos, context)
                                    //navController.navigate("player")

                                }
                                contentType.startsWith("video/") -> {
                                    val i = Intent(context, VideoPlayerActivity::class.java)
                                    if (enclosure.url.isEmpty()) {
                                        throw Exception("Enclosure is NULL. Enclosure ID was '" + enclosure.slug + "'")
                                    }
                                    i.data = Uri.parse("skyloft:enclosure:" + enclosure.slug)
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
                        } else if (e.externalUrl != null) {
                            val i = Intent(Intent.ACTION_VIEW)
                            i.data = Uri.parse(e.externalUrl)
                            context.startActivity(i)
                        } else if (enclosure.externalUrl != null) {
                            val i = Intent(Intent.ACTION_VIEW)
                            i.data = Uri.parse(enclosure.externalUrl)
                            context.startActivity(i)
                        }
                    }
                    }
                },
                onFavoriteEpisodeClick = {
                    model.toggleFavorite(context)
                },
                onShareClicked = {
                    model.startShare(context)
                }
            )
        } else {
            LabelText(text = "An error occurred when loading the episode")
        }
    }
}
