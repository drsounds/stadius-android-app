package se.stadius.app.repository

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.util.Log
import androidx.preference.PreferenceManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.models.PlayableCreativeNode
import se.stadius.app.models.PlayerItem
import se.stadius.app.service.AudioPlayerService

interface PlayerService {

}

@Module
@InstallIn(
    ViewModelComponent::class
)
class PlayerModule {
    @Provides
    @ViewModelScoped
}

class PlayerRepositoryImpl {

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
                    saveState(pos, d, context!!)
                }
            }
            if (playerItem.value != null) {
                audioPlayerService!!.load(playerItem.value!!.playable)
            }
            bound = true
        }

        override fun onServiceDisconnected(arg0: ComponentName) {
            bound = false
        }
    }
    fun loadPlayerItem(playable: PlayableCreativeNode?, pos : Long) {
        this.playerItem.value = PlayerItem()
        this.playerItem.value!!.playable = playable
        this.color.value = this.playerItem.value!!.playable!!.color
        val i = Intent(context, AudioPlayerService::class.java)

        if (!bound) {
            context.bindService(i, connection, Context.BIND_AUTO_CREATE)
            Log.v("binding service", "")
        }
        Log.v("playerItem", playerItem.value!!.playable!!.name)
        if (bound && audioPlayerService != null) {
            audioPlayerService!!.load(playable)
        }
    }
}

abstract class PlayerRepository {
    abstract fun hideMiniPlayer()
    abstract fun showMiniPlayer()
    abstract fun loadPlayerItem(playable: PlayableCreativeNode?, pos : Long)
}