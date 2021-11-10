package se.stadius.app.ui.screen

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import se.stadius.app.models.Enclosure
import se.stadius.app.service.AudioPlayerService

@Composable
fun PlayerScreen(navController: NavController, playerViewController : PlayerViewModel) {

}

class PlayerViewModel : ViewModel() {
    var track by mutableStateOf<Enclosure?>(null)
    var audioPlayerServiceBinder by mutableStateOf<AudioPlayerService.LocalBinder?>(null)
    var audioPlayerService by mutableStateOf<AudioPlayerService?>(null)
    var bound by mutableStateOf(false)
    private val connection = object : ServiceConnection {

        override fun onServiceConnected(className: ComponentName, service: IBinder) {
            // We've bound to LocalService, cast the IBinder and get LocalService instance
            val binder = service as AudioPlayerService.LocalBinder
            audioPlayerService = binder.getService()
            bound = true
        }

        override fun onServiceDisconnected(arg0: ComponentName) {
            bound = false
        }
    }
    fun playTrack(track : Enclosure?, context : Context) {
        this.track = track
        val i = Intent(context, AudioPlayerService::class.java)
        ContextCompat.startForegroundService(context, i)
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
    fun seek(pos : Int) {
        if (bound && audioPlayerService != null) {
            audioPlayerService!!.seek(pos)
        }
    }
    init {

    }
}