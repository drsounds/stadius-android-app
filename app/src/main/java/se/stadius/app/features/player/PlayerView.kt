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
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.AppState
import se.stadius.app.R
import se.stadius.app.models.Enclosure
import se.stadius.app.models.PlayerItem
import se.stadius.app.playerViewModel
import se.stadius.app.ui.component.GenericView
import se.stadius.app.ui.component.WebImage
import se.stadius.app.utils.colorFromHTML
import se.stadius.app.utils.navigateStadiusUri

@ExperimentalCoilApi
@SuppressLint("UnrememberedMutableState")
@Composable
fun PlayerView(
    navController: NavController,
    playbackState: Int,
    duration: Long,
    position: Long,
    item: PlayerItem,
    color: Color,
    foreColor: Color,
    onTogglePlayPause : () -> Unit,
    onSeeked : (Long) -> Unit,
    onSkipBack15 : () -> Unit,
    onSkipForward15 : () -> Unit,
    onVibrantPaletteReceived: (Palette?) -> Unit
) {
    val context = LocalContext.current
    var seekPosition by mutableStateOf(0.0f)
    var isSeeking by mutableStateOf(false)

    GenericView(
        color = color,
        imageUrl = null,
        height = 300f,
        colorScheme = null
    ) {
        Row(
            modifier=Modifier.height(80.dp)
        ) {

        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.padding(50.dp)
            ) {
                if (item.imageUrl != null) {
                    WebImage(
                        item.imageUrl,
                        onVibrantPaletteReceived = { colors ->
                            if (colors != null) {
                               onVibrantPaletteReceived(colors)
                            }
                        }
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier=Modifier.padding(horizontal=33.dp)
            ) {
                Text(
                    item.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    modifier = Modifier.padding(3.dp),
                    color = foreColor
                )
            }
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.clickable {
                    navigateStadiusUri(
                        navController,
                        item!!.uri!!,
                        context
                    )
                }
            ) {
                if (item.contextName != null) {
                    Text(
                        item.contextName,
                        modifier = Modifier.padding(3.dp),
                        color=foreColor
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier=Modifier.padding(horizontal=50.dp)

            ) {
                var pos : Float = 0.0f
                if (duration > 0 && position > 0) {
                    pos = position.toFloat()
                    if (isSeeking) {
                        pos = seekPosition.toFloat()
                    }
                }
                if (pos >= 0 && duration >= 0)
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
                    },
                    colors=SliderDefaults.colors(
                        thumbColor=foreColor,
                        activeTrackColor=foreColor
                    )
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                IconButton(
                    onClick = {
                        onSkipBack15()
                    },
                ) {
                    Icon(
                        painter=painterResource(R.drawable.ic_skip_back_15),
                        "skip_back_15",
                        tint = foreColor,
                        modifier = Modifier.size(128.dp)
                    )
                }
                IconButton(
                    onClick = {
                        onTogglePlayPause()
                    },
                    modifier=Modifier.size(88.dp)
                ) {
                    if (playbackState == PlaybackState.STATE_PLAYING) {
                        Icon(
                            painter = painterResource(R.drawable.ic_pause),
                            "pause",
                            tint = foreColor,
                            modifier = Modifier.size(388.dp),
                        )
                    } else {
                        Icon(
                            painter = painterResource(R.drawable.ic_play),
                            "play",
                            tint = foreColor,
                            modifier = Modifier.size(188.dp),
                        )
                    }
                }
                IconButton(
                    onClick = {
                        onSkipForward15()
                    },
                ) {
                    Icon(
                        painter=painterResource(R.drawable.ic_skip_forward_15),
                        "skip_forward_15",
                        tint = foreColor,
                        modifier = Modifier.size(128.dp)
                    )
                }
            }
        }
    }
}