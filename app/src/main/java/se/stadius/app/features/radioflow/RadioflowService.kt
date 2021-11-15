package se.stadius.app.features.radioflow

import android.app.Service
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.media.AudioManager
import android.os.Binder
import android.os.IBinder
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.preference.PreferenceManager
import kotlinx.coroutines.*
import se.stadius.app.db
import se.stadius.app.models.PlayerItem
import se.stadius.app.playerViewModel
import se.stadius.app.repositories.ShowRepository
import se.stadius.app.service.AudioPlayerService

class RadioflowService : Service() {
    override fun onBind(intent: Intent?): IBinder? {
        return LocalBinder()
    }

    var audioPlayerService : AudioPlayerService? = null
    var playerItem : PlayerItem? = null

    @DelicateCoroutinesApi
    private val connection = object : ServiceConnection {

        override fun onServiceConnected(className: ComponentName, service: IBinder) {
            // We've bound to LocalService, cast the IBinder and get LocalService instance
            val binder = service as AudioPlayerService.LocalBinder
            audioPlayerService = binder.getService()
            audioPlayerService!!.onPlaybackStateChange = {
                    state, d->

            }
            audioPlayerService!!.onPositionChanged = {
                    pos, d ->

            }
            if (playerItem != null) {
                audioPlayerService!!.load(playerItem!!)
            }
            bound = true
        }

        override fun onServiceDisconnected(arg0: ComponentName) {
            bound = false
        }
    }
    var isRadioflowActive : Boolean = false
    var bound = false
    @DelicateCoroutinesApi
    fun playTrack(playerItem: PlayerItem) {
        this.playerItem = playerItem
        val i = Intent(this, AudioPlayerService::class.java)

        if (!bound) {
            bindService(i, connection, Context.BIND_AUTO_CREATE)
        }
        if (audioPlayerService != null) {
            audioPlayerService!!.load(playerItem)
            audioPlayerService!!.play()
        }
    }

    /**
     * Class used for the client Binder.  Because we know this service always
     * runs in the same process as its clients, we don't need to deal with IPC.
     */
    inner class LocalBinder : Binder() {
        // Return this instance of LocalService so clients can call public methods
        fun getService(): RadioflowService = this@RadioflowService
    }
    val scope = CoroutineScope(Job() + Dispatchers.Main)
    fun mashCast() {
        if (!isRadioflowActive) {
            return
        }
        scope.launch {
            val shows = db!!.favoriteDao().loadAllSavedObjectsByType("show")
            for (show in shows) {
                val url = show.contentUrl
                val loadedShow = ShowRepository().loadPodcast(url, this@RadioflowService)
                val episodes = loadedShow.episodes
                if (episodes.count() > 0) {
                    val latestEpisode = episodes[0]
                    val sharedPref = PreferenceManager.getDefaultSharedPreferences(this@RadioflowService)
                    val latestEpisodeGuid = sharedPref.getString("${show.uri}:last", null)
                    if (latestEpisodeGuid == latestEpisodeGuid) {
                        if (latestEpisode.enclosures.count() > 0) {
                            val enclosure = latestEpisode.enclosures.first()
                            playerViewModel.playTrack(enclosure, this@RadioflowService, focusType = AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                        }
                    }
                }
            }
        }
    }
}