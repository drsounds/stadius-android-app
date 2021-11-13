package se.stadius.app.features.player

import PlayerState
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.media.session.PlaybackState
import android.os.IBinder
import android.provider.Settings.Global.getString
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.R
import se.stadius.app.models.Enclosure
import se.stadius.app.service.AudioPlayerService


class PlayerViewModel : ViewModel() {
    var context : Context? = null
    var playbackState : MutableLiveData<Int> = MutableLiveData(PlaybackState.STATE_NONE)
    var track : MutableLiveData<Enclosure?> = MutableLiveData(null)
    var position  : MutableLiveData<Long> = MutableLiveData(0)
    var duration : MutableLiveData<Long> = MutableLiveData(0)
    var color : MutableLiveData<Color> = MutableLiveData(Color.Gray)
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
                    if (context != null) {
                        val sharedPref = context?.getSharedPreferences("prefs", Context.MODE_PRIVATE)

                        with (sharedPref!!.edit()) {
                            val gson = Gson()
                            val playerState = PlayerState(
                                position = pos,
                                duration = d,
                                enclosure = track.value
                            )
                            val json = gson.toJson(playerState)
                            putString("playerState", json)
                        }

                    }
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
    fun seekTo(pos : Long) {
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