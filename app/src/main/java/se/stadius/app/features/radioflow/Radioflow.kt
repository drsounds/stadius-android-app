package se.stadius.app.features.radioflow

import android.content.*
import android.media.AudioManager
import android.os.IBinder
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.preference.PreferenceManager
import kotlinx.coroutines.*
import se.stadius.app.db
import se.stadius.app.models.MusicTrack
import se.stadius.app.models.PlayerItem
import se.stadius.app.playerViewModel
import se.stadius.app.radioflowViewModel
import se.stadius.app.repositories.ShowRepository
import se.stadius.app.service.AudioPlayerService

class Radioflow : BroadcastReceiver() {
    var radioflowService : RadioflowService? = null
    var playbacckState : Int = 0
    var playerItem : PlayerItem? = null
    @DelicateCoroutinesApi
    private val connection = object : ServiceConnection {

        override fun onServiceConnected(className: ComponentName, service: IBinder) {
            // We've bound to LocalService, cast the IBinder and get LocalService instance
            val binder = service as RadioflowService.LocalBinder
            radioflowService = binder.getService()

            if (playerItem != null) {
                 radioflowService!!.mashCast()
            }
            bound = true
        }

        override fun onServiceDisconnected(arg0: ComponentName) {
            bound = false
        }
    }
    var bound = false
    @DelicateCoroutinesApi
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent != null && context != null) {
            val action = intent.action;

            if (action == "com.spotify.music.metadatachanged") {
                val trackId = intent.getStringExtra("id");
                val artistName = intent.getStringExtra("artist");
                val albumName = intent.getStringExtra("album");
                val trackName = intent.getStringExtra("track");
                val trackLengthInSec = intent.getIntExtra("length", 0);
                radioflowViewModel.setMusicTrack(
                    MusicTrack(
                        trackId,
                        trackName,
                        artistName,
                        albumName,
                        trackLengthInSec
                    )
                )

                if (!bound) {
                    val i = Intent(context, AudioPlayerService::class.java)
                    context.bindService(i, connection, Context.BIND_AUTO_CREATE)
                }
                if (bound && radioflowService != null) {
                    radioflowService!!.mashCast()
                }
            }
        }
    }
}