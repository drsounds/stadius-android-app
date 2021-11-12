package se.stadius.app.ui.views

import android.annotation.SuppressLint
import android.media.session.PlaybackState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.R
import se.stadius.app.models.Enclosure
import se.stadius.app.playerViewModel
import se.stadius.app.ui.component.WebImage
import se.stadius.app.utils.colorFromHTML


@ExperimentalCoilApi
@SuppressLint("UnrememberedMutableState")
@Composable
fun MiniPlayerView(
    navController: NavController,
    playbackState: Int,
    track: Enclosure,
    color: Color,
    duration: Long,
    position: Long,
    onTogglePlayPause : () -> Unit
) {
    if (track.episode != null) {
        val episode = track.episode!!
        Column(
            modifier = Modifier
                .padding(0.dp)
                .shadow(25.dp)
                .clip(RoundedCornerShape(9.dp))
                .height(70.dp)
                .fillMaxWidth(1f)
                .background(color!!)
                .padding(0.dp)
                .clickable {
                    navController.navigate("player")
                }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                WebImage(
                    url = episode.imageUrl!!
                )
                Column(
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(0.dp).weight(1f)
                ) {
                    if (episode.name != null) {
                        Text(episode.name, fontSize=10.sp, modifier=Modifier.padding(5.dp))
                    }
                    if (episode.season != null) {
                        val season = episode.season
                        val show = season.show
                        if (show.name != null) {
                            Text(show.name, fontSize=10.sp, modifier=Modifier.padding(5.dp))
                        }

                    }
                }
                IconButton(onClick = {
                    onTogglePlayPause()
                }) {
                    if (playbackState == PlaybackState.STATE_PLAYING) {
                        Icon(
                            painter= painterResource(R.drawable.ic_pause),
                            "pause",
                            modifier=Modifier.size(258.dp)
                        )
                    } else {
                        Icon(
                            painter= painterResource(R.drawable.ic_play),
                            "play",
                            modifier=Modifier.size(258.dp)
                        )
                    }
                }
            }
            if (duration > 0 && position > 0) {
                LinearProgressIndicator(progress = position.toFloat() / duration.toFloat(), modifier = Modifier.height(28.dp))
            }
        }
    }
}