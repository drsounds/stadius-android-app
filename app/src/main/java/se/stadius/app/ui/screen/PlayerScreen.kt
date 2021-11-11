package se.stadius.app.ui.screen

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.media.session.PlaybackState
import android.os.IBinder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.models.Enclosure
import se.stadius.app.service.AudioPlayerService

@Composable
fun PlayerScreen(navController: NavController, playerViewController : PlayerViewModel) {

}

class PlayerViewModel : ViewModel() {
    var context : Context? = null
    var playbackState : MutableLiveData<Int> = MutableLiveData(PlaybackState.STATE_NONE)
    var track : MutableLiveData<Enclosure?> = MutableLiveData(null)
    var position  : MutableLiveData<Long> = MutableLiveData(0)
    var duration : MutableLiveData<Long> = MutableLiveData(0)
    var color : MutableLiveData<Color> = MutableLiveData(Color.Black)
    var audioPlayerServiceBinder by mutableStateOf<AudioPlayerService.LocalBinder?>(null)
    var audioPlayerService by mutableStateOf<AudioPlayerService?>(null)
    var bound by mutableStateOf(false)
    private val connection = object : ServiceConnection {

        override fun onServiceConnected(className: ComponentName, service: IBinder) {
            // We've bound to LocalService, cast the IBinder and get LocalService instance
            val binder = service as AudioPlayerService.LocalBinder
            audioPlayerService = binder.getService()
            audioPlayerService!!.onPlaybackStateChange = {
                state, d->
                GlobalScope.launch(Dispatchers.Main) {
                    playbackState.value = state
                    duration.value = d
                }
            }
            audioPlayerService!!.onPositionChanged = {
                pos, d ->
                GlobalScope.launch(Dispatchers.Main) {
                    position.value = pos
                    duration.value = d
                }
            }
            audioPlayerService!!.load(track.value)
            bound = true
        }

        override fun onServiceDisconnected(arg0: ComponentName) {
            bound = false
        }
    }
    fun playTrack(track : Enclosure?, context : Context) {
        this.track.value = track
        val i = Intent(context, AudioPlayerService::class.java)
        this.context = context
        context.bindService(i, connection, Context.BIND_AUTO_CREATE)
        if (bound && audioPlayerService != null) {
            audioPlayerService!!.load(track)
        }

    }
    fun play() {
        if (bound && audioPlayerService != null) {
            audioPlayerService!!.play()
        }
    }
    fun stop() {
        if (bound && audioPlayerService != null) {
            audioPlayerService!!.stop()
        }

    }
    fun seek(pos : Long) {
        if (bound && audioPlayerService != null) {
            audioPlayerService!!.seek(pos)
        }
    }
    fun resume() {
        if (bound && audioPlayerService != null) {
            audioPlayerService!!.resume()
            playbackState.value = PlaybackState.STATE_PLAYING
        }
    }
    fun pause() {
        if (bound && audioPlayerService != null) {
            audioPlayerService!!.pause()
            playbackState.value = PlaybackState.STATE_PAUSED
        }

    }
    fun togglePlayPause() {
        if (bound && audioPlayerService != null) {
            if (playbackState.value == PlaybackState.STATE_PLAYING) {
                pause()
            } else {
                resume()
            }
        }
    }
}