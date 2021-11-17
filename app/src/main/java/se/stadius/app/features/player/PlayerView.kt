package se.stadius.app.ui.views

import android.annotation.SuppressLint
import android.media.session.PlaybackState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.material.Button
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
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
import se.stadius.app.models.Enclosure
import se.stadius.app.ui.component.GenericView
import se.stadius.app.ui.component.WebImage
import se.stadius.app.utils.colorFromHTML
import se.stadius.app.utils.navigateStadiusUri

@SuppressLint("UnrememberedMutableState")
@Composable
fun PlayerView(
    navController: NavController,
    playbackState: Int,
    duration: Long,
    position: Long,
    track: Enclosure,
    color: Color,
    onTogglePlayPause : () -> Unit,
    onSeeked : (Long) -> Unit
) {
    val context = LocalContext.current
    var seekPosition by mutableStateOf(0.0f)
    var isSeeking by mutableStateOf(false)

    if (track.episode != null) {
        val episode = track.episode
        GenericView(
            color = color,
            imageUrl = null,
            height = 300f,
            colorScheme = null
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
                            /*onVibrantPaletteReceived = { colors ->
                                if (colors != null) {
                                    playerViewModel.color.value = Color(colors.getDarkMutedColor(color!!.value.toInt()))

                                }
                            }*/
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.clickable {
                        navigateStadiusUri(
                            navController,
                            track.episode.uri!!,
                            context
                        )
                    }
                ) {
                    if (track.episode!!.name != null) {
                        Text(
                            track.episode!!.name!!,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(13.dp)
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.clickable {
                        navigateStadiusUri(
                            navController,
                            track.episode!!.season!!.show!!.uri!!,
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
                    if (duration > 0 && position > 0) {
                        var pos = position.toFloat()
                        if (isSeeking) {
                            pos = seekPosition.toFloat()
                        }
                        Slider(
                            value = pos,
                            valueRange=0f..duration.toFloat(),
                            onValueChange = {
                                value : Float ->
                                seekPosition = value
                                isSeeking = true

                            },
                            onValueChangeFinished = {
                                onSeeked((seekPosition).toLong())
                                isSeeking = false
                            }
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    IconButton(onClick = {
                        onTogglePlayPause()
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