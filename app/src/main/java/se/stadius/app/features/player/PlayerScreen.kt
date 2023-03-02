@file:Suppress("OPT_IN_IS_NOT_ENABLED")

package se.stadius.app.features.player

import android.util.Log
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import com.google.accompanist.pager.ExperimentalPagerApi
import se.stadius.app.playerViewModel
import se.stadius.app.themeViewModel
import se.stadius.app.ui.theme.StadiusTheme
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalComposeUiApi::class)
@ExperimentalTime
@ExperimentalPagerApi
@ExperimentalAnimationApi
@ExperimentalCoilApi
@Composable
fun PlayerScreen(navController: NavController, onDismissRequest: () -> Unit, model : PlayerViewModel = viewModel()) {
    val position by model.position.observeAsState(0)
    val duration by model.duration.observeAsState(0)
    val item by model.playerItem.observeAsState(null)
    val color by model.color.observeAsState(Color.Transparent)
    val foreColor by model.foreColor.observeAsState(Color.White)
    val playbackState by model.playbackState.observeAsState(0)
    val context = LocalContext.current
    Dialog(
        properties = DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = onDismissRequest
    ) {
        StadiusTheme(
            defaultDarkTheme = true,
            themeViewModel = themeViewModel
        ) {
            Box(
                modifier = Modifier.background(Color.Black).fillMaxSize(1f)
            ) {
                if (item != null && color != null) {
                    PlayerView(
                        navController,
                        playbackState,
                        duration!!,
                        position!!,
                        item!!,
                        color!!,
                        foreColor!!,
                        onTogglePlayPause = {
                            playerViewModel.togglePlayPause()
                        },
                        onSeeked = { p ->
                            playerViewModel.seekTo(p)
                        },
                        onSkipBack15 = {
                            playerViewModel.skip(-15L)
                        },
                        onSkipForward15 = {
                            playerViewModel.skip(+15L)
                        },
                        onVibrantPaletteReceived = { colors ->
                            /*if (colors != null) {
                                Log.v("PlayerScreen", "Color palette received")
                                model.color.value =
                                    Color(colors.getDarkMutedColor(Color.Black.toArgb()))
                                model.foreColor.value =
                                    Color(colors.getLightVibrantColor(Color.White.toArgb()))
                            } else {
                                Log.v("PlayerScreen", "Color palette not found")
                            }*/
                        },
                        onCreateSegmentClicked = { pos, duration, name ->
                            model.createSegment(pos, duration, name, context)
                        },
                        onDismissRequest = onDismissRequest,
                        onShareClicked = {
                            model.startShare(context)
                        }
                    )
                } else {
                    Box {

                    }
                }
            }
        }
    }
}