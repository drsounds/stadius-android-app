package se.stadius.app.ui.views

import android.annotation.SuppressLint
import android.media.session.PlaybackState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.material.Button
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import se.stadius.app.AppState
import se.stadius.app.R
import se.stadius.app.ui.component.GenericView
import se.stadius.app.ui.component.WebImage
import se.stadius.app.ui.screen.PlayerViewModel
import se.stadius.app.utils.colorFromHTML
import se.stadius.app.utils.navigateStadiusUri

@SuppressLint("UnrememberedMutableState")
@Composable
fun PlayerView(navController: NavController, playerViewModel: PlayerViewModel) {
    var position by mutableStateOf(playerViewModel.position.value)
    var duration by mutableStateOf(playerViewModel.duration.value)
    var track by mutableStateOf(playerViewModel.track.value)
    var color by mutableStateOf(playerViewModel.color.value)
    var playbackState by mutableStateOf(playerViewModel.playbackState.value)
    val context = LocalContext.current
    playerViewModel.playbackState.observe(LocalLifecycleOwner.current) {
        value -> playbackState = value
    }
    playerViewModel.position.observe(LocalLifecycleOwner.current) {
        value -> position = value
    }
    playerViewModel.duration.observe(LocalLifecycleOwner.current) {
            value -> duration = value
    }
    playerViewModel.track.observe(LocalLifecycleOwner.current) {
            value -> track = value
    }
    playerViewModel.color.observe(LocalLifecycleOwner.current) {
            value -> color = value
            AppState.backgroundColor.value = value.copy(alpha = 0.7f)
    }
    if (track != null) {

        if (track!!.episode != null) {
            val episode = track!!.episode
            GenericView(
                color = color!!,
                imageUrl = null,
                height = 300f,
                colorScheme = null,
                onVibrantColorPaletteGenerated = {
                        colors ->

                }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        if (episode!!.imageUrl != null) {
                            WebImage(
                                episode!!.imageUrl!!,
                                onVibrantPaletteReceived = { colors ->
                                    if (colors != null) {
                                        playerViewModel.color.value = Color(colors.getDarkMutedColor(color!!.value.toInt()))

                                    }
                                }
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (track!!.episode!!.name != null) {
                            Text(
                                track!!.episode!!.name!!,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                modifier = Modifier.padding(13.dp)
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.clickable {
                            navigateStadiusUri(
                                navController,
                                track!!.episode!!.url!!,
                                context
                            )
                        }
                    ) {
                        if (track!!.episode!!.season != null && track!!.episode!!.season!!.show.name != null) {
                            Text(
                                track!!.episode!!.season!!.show.name!!,
                                modifier = Modifier.padding(13.dp)
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier=Modifier.padding(30.dp)

                    ) {
                        if (duration!! > 0 && position!! > 0) {
                            Slider(
                                value = position!!.toFloat() / duration!!.toFloat(),
                                onValueChange = { value ->
                                    playerViewModel.seek((value * duration!!).toLong())
                                }
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        IconButton(onClick = {
                            playerViewModel.togglePlayPause()
                        }) {
                            if (playbackState == PlaybackState.STATE_PLAYING) {
                               Icon(
                                   painter=painterResource(R.drawable.ic_pause),
                                   "pause",
                                   modifier=Modifier.size(258.dp)
                               )
                            } else {
                                Icon(
                                    painter=painterResource(R.drawable.ic_play),
                                    "play",
                                    modifier=Modifier.size(258.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}