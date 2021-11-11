package se.stadius.app.ui.views

import android.annotation.SuppressLint
import android.media.session.PlaybackState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.Button
import androidx.compose.material.Slider
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.NavController
import se.stadius.app.ui.component.GenericView
import se.stadius.app.ui.component.WebImage
import se.stadius.app.ui.screen.PlayerViewModel
import se.stadius.app.utils.colorFromHTML

@SuppressLint("UnrememberedMutableState")
@Composable
fun PlayerView(navController: NavController, playerViewModel: PlayerViewModel) {
    var position by mutableStateOf(playerViewModel.position.value)
    var duration by mutableStateOf(playerViewModel.duration.value)
    var track by mutableStateOf(playerViewModel.track.value)
    var playbackState by mutableStateOf(playerViewModel.playbackState.value)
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
    if (track != null) {

        if (track!!.episode != null) {
            val episode = track!!.episode
            GenericView(
                color = colorFromHTML(episode!!.color),
                imageUrl = episode!!.imageUrl,
                height = 300f,
                colorScheme = null
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (episode!!.imageUrl != null) {
                        WebImage(
                            episode!!.imageUrl!!
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center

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
                        Button(onClick = {
                            playerViewModel.togglePlayPause()
                        }) {
                            if (playbackState == PlaybackState.STATE_PLAYING) {
                                Text("Pause")
                            } else {
                                Text("Play")
                            }
                        }
                    }
                }
            }
        }
    }
}