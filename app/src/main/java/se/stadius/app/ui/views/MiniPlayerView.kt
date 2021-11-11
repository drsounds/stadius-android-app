package se.stadius.app.ui.views

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import se.stadius.app.ui.component.WebImage
import se.stadius.app.ui.screen.PlayerViewModel
import se.stadius.app.utils.colorFromHTML


@SuppressLint("UnrememberedMutableState")
@Composable
fun MiniPlayerView(navController: NavController, playerViewModel: PlayerViewModel) {
    var position by mutableStateOf(playerViewModel.position.value)
    var duration by mutableStateOf(playerViewModel.duration.value)
    var track by mutableStateOf(playerViewModel.track.value)
    var color by mutableStateOf(playerViewModel.color.value)
    var playbackState by mutableStateOf(playerViewModel.playbackState.value)
    playerViewModel.playbackState.observe(LocalLifecycleOwner.current) {
            value -> playbackState = value
    }
    playerViewModel.position.observe(LocalLifecycleOwner.current) {
            value -> position = value
    }
    playerViewModel.track.observe(LocalLifecycleOwner.current) {
            value -> track = value
    }
    playerViewModel.duration.observe(LocalLifecycleOwner.current) {
            value -> duration = value
    }
    playerViewModel.color.observe(LocalLifecycleOwner.current) {
            value -> color = value
    }
    if (track != null) {
        if (track!!.episode != null) {
            val episode = track!!.episode!!
            Column(
                modifier = Modifier
                    .padding(0.dp)
                    .shadow(25.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .height(50.dp)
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
                        url = episode.imageUrl!!,
                        onVibrantPaletteReceived = {
                            colors ->
                            if (colors != null) {
                                color = Color(colors.getDarkMutedColor(color!!.value.toInt()))
                            }
                        }
                    )
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(0.dp)
                    ) {
                        if (episode.name != null) {
                            Text(episode.name, modifier=Modifier.padding(5.dp))
                        }
                        if (episode.season != null) {
                            val season = episode.season
                            val show = season.show
                            if (show.name != null) {
                                Text(show.name, modifier=Modifier.padding(5.dp))
                            }

                        }
                    }
                }
                if (duration!! > 0 && position!! > 0) {
                    LinearProgressIndicator(progress = position!!.toFloat() / duration!!.toFloat())
                }
            }
        }
    }
}