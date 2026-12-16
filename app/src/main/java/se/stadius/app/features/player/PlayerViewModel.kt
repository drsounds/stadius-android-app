package se.stadius.app.features.player

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.media.session.PlaybackState
import android.os.IBinder
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.preference.PreferenceManager
import com.facebook.stetho.json.ObjectMapper
import com.google.gson.Gson
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.service.StadiusServices
import se.stadius.app.models.*
import se.stadius.app.service.AudioPlayerService


class PlayerViewModel : ViewModel() {
    var context : Context? = null
    var playbackState : MutableLiveData<Int> = MutableLiveData(PlaybackState.STATE_NONE)
    var playerItem : MutableLiveData<PlayerItem?> = MutableLiveData(null)
    var position  : MutableLiveData<Long> = MutableLiveData(0)
    var startPosition : MutableLiveData<Long> = MutableLiveData(0)
    var duration : MutableLiveData<Long> = MutableLiveData(0)
    var color : MutableLiveData<Color> = MutableLiveData(Color.Gray)
    var foreColor : MutableLiveData<Color> = MutableLiveData(Color.White)
    var audioPlayerServiceBinder by mutableStateOf<AudioPlayerService.LocalBinder?>(null)
    var audioPlayerService by mutableStateOf<AudioPlayerService?>(null)
    var bound by mutableStateOf(false)
    var playableContext: MutableLiveData<Node> = MutableLiveData(null)
    var isMiniPlayerHidden : MutableLiveData<Boolean> = MutableLiveData(false)
    var isShowingPlayer : MutableLiveData<Boolean> = MutableLiveData(false)
    // Set by playTrack() until the service is bound, which then starts playback.
    private var playWhenBound = false

    @DelicateCoroutinesApi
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
                    // Only while actually playing: the service reports its
                    // position on a timer even when idle, and a freshly
                    // restored (not yet seeked) player sits at 0 - recording
                    // that would wipe out the saved history position.
                    if (audioPlayerService?.isPlaying() == true) {
                        recordHistory(pos, d)
                    }
                }
            }
            if (playerItem.value != null) {
                audioPlayerService!!.load(playerItem.value!!.playable)
            }
            bound = true
            // playTrack() was called before the service was bound: start it now.
            if (playWhenBound) {
                playWhenBound = false
                play()
            }
        }

        override fun onServiceDisconnected(arg0: ComponentName) {
            bound = false
        }
    }
    fun hideMiniPlayer() {
        this.isMiniPlayerHidden.value = true
    }
    fun showMiniPlayer() {
        this.isMiniPlayerHidden.value = false
    }
    fun closePlayer(context: Context) {
        if (bound && audioPlayerService != null) {
            stop()
            playerItem.value = null
            val sharedPref = PreferenceManager.getDefaultSharedPreferences(context)
            if (sharedPref != null) {
                with(sharedPref.edit()) {
                    remove("stadius:player")
                    apply()
                }
            }
        }
    }
    private fun recordHistory(pos: Long, duration: Long, force: Boolean = false) {
        val playable = playerItem.value?.playable ?: return
        val ctx = context ?: return
        StadiusServices.library(ctx).recordProgress(playable, pos, duration, force)
    }

    // Flushes the exact current position to the history, bypassing the
    // write throttling - used right before playback pauses or stops. Same
    // "only while playing" rule as the position callback above.
    private fun flushHistory() {
        val service = audioPlayerService ?: return
        if (!service.isPlaying()) return
        recordHistory(service.getPosition(), service.getDuration(), force = true)
    }

    fun saveState(pos : Long, duration: Long, context: Context) {
        val sharedPref = PreferenceManager.getDefaultSharedPreferences(context)

        with (sharedPref!!.edit()) {
            if (playerItem.value != null) {
                val gson = Gson()
                var playable = PlayableCreativeNode()

                val playerState = PlayerState(
                    position = pos,
                    duration = duration,
                    playable = playerItem.value!!.playable!!.toPlayable()
                )
                try {
                    val json = gson.toJson(playerState)
                    putString("stadius:player", json)
                    putLong("${playerItem.value!!.uri}:position", pos)
                    putLong("${playerItem.value!!.uri}:duration", duration)
                    apply()
                } catch (e : Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
    @DelicateCoroutinesApi
    fun loadPlayerItem(playable: PlayableCreativeNode?, pos : Long, context : Context) {
        this.playerItem.value = PlayerItem().apply {
            this.playable = playable
            // The show (or other context) it's played from: the mini player's second line.
            this.context = playable?.belongsTo ?: playable?.belongsToContext
        }
        this.color.value = this.playerItem.value!!.playable!!.color
        val i = Intent(context, AudioPlayerService::class.java)
        this.context = context
        if (!bound) {
            context.bindService(i, connection, Context.BIND_AUTO_CREATE)
            Log.v("binding service", "")
        }
        Log.v("playerItem", playerItem.value!!.playable!!.name)
        if (bound && audioPlayerService != null) {
            audioPlayerService!!.load(playable)
        }
    }

    fun startShare(context: Context) {
        val share = Intent(Intent.ACTION_SEND)
        share.type = "text/plain"
        share.addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT)

        // Add data to the intent, the receiving app will decide
        // what to do with it.

        // Add data to the intent, the receiving app will decide
        // what to do with it.
        share.putExtra(Intent.EXTRA_SUBJECT, playerItem.value!!.playable!!.name)
        share.putExtra(
            Intent.EXTRA_TEXT,
            // The service's own link (Space Play: play.spacify.se), else the old open.skyloft.nu one.
            playerItem.value!!.playable!!.url
        )
        context.startActivity(Intent.createChooser(share, "Share link!"));
    }

    @OptIn(DelicateCoroutinesApi::class)
    fun createSegment(position: Long, duration: Long, name: String, context: Context) {
        if (this.playerItem.value != null) {
            val playerItem = this.playerItem.value!!
            val segments = playerItem.uri!!.split(":")
            if (segments[1] == "episode") {
                val episodeId = segments[2]
                viewModelScope.launch {
                    val stadiusService = StadiusServices.show(context)
                    val segment = stadiusService.createSegmentFromPosition(
                        episodeId,
                        name,
                        position,
                        duration
                    )
                    if (segment != null) {
                        GlobalScope.launch(Dispatchers.Main) {
                            playerItem.playable!!.segments.add(segment)
                            playerItem.playable!!.segments.sortBy {
                                it -> it.position
                            }
                        }

                    }
                }
            }
        }
    }

    /**
     * Starts [track] (an audio enclosure) in the persistent audio player from [position] ms,
     * without leaving the current view: the mini player above the tab bar shows it, and
     * tapping that opens the full player.
     */
    @OptIn(DelicateCoroutinesApi::class)
    fun playTrack(track : PlayableCreativeNode, position: Long, context : Context) {
        // loadPlayerItem() loads it into the service when it's already bound.
        loadPlayerItem(track, position, context)
        startPosition.value = position
        this.position.value = position
        playbackState.value = PlaybackState.STATE_PLAYING
        Log.v("track", track.name)
        if (bound && audioPlayerService != null) {
            play()
        } else {
            // Not bound to the service yet: onServiceConnected() starts it.
            playWhenBound = true
        }
        viewModelScope.launch {
            try {
                StadiusServices.music(context)?.registerStream(track.uri)
            } catch (e: Exception) {
                Log.w("PlayerViewModel", "registerStream failed", e)
            }
        }
    }

    /** True when [uri] is what the audio player has loaded (playing or paused). */
    fun isCurrent(uri: String?): Boolean = uri != null && playerItem.value?.playable?.uri == uri

    @OptIn(DelicateCoroutinesApi::class)
    fun loadState(context: Context) {

        val sharedPref = PreferenceManager.getDefaultSharedPreferences(context)
        if (sharedPref != null) {
            val jsonPlayerState = sharedPref.getString("stadius:player", null)
            if (jsonPlayerState != null) {
                val gson = Gson()
                val playerState = gson.fromJson(jsonPlayerState, PlayerState::class.java)

                if (playerState?.playable != null) {
                    loadPlayerItem(playerState.playable!!, playerState.position, context)

                    startPosition.value = playerState.position
                    position.value = playerState.position
                    duration.value = playerState.duration
                    playbackState.value = PlaybackState.STATE_PAUSED

                }
            }
        }
    }
    init {
    }
    fun play() {
        if (bound && audioPlayerService != null) {
            audioPlayerService!!.play()
            if (startPosition.value != null) {
                if (startPosition.value!! > 0) {
                    seekTo(startPosition.value!!)
                    startPosition.value = 0
                }
            }
        }
    }
    fun stop() {
        if (bound && audioPlayerService != null) {
            flushHistory()
            audioPlayerService!!.stop()
        }

    }
    fun seekTo(pos : Long) {
        if (bound && audioPlayerService != null) {
            audioPlayerService!!.seek(pos)
        }
    }
    /** Jumps [offset] milliseconds forward (negative: back). */
    fun skip(offset : Long) {
        if (bound && audioPlayerService != null) {
            audioPlayerService!!.seek(audioPlayerService!!.getPosition() + offset)
        }
    }
    fun resume() {
        if (bound && audioPlayerService != null) {
            audioPlayerService!!.resume()
            playbackState.value = PlaybackState.STATE_PLAYING
            if (startPosition.value != null) {
                if (startPosition.value!! > 0) {
                    seekTo(startPosition.value!!)
                    startPosition.value = 0
                }
            }
        }
    }
    fun pause() {
        if (bound && audioPlayerService != null) {
            flushHistory()
            audioPlayerService!!.pause()
            playbackState.value = PlaybackState.STATE_PAUSED
        }

    }
    fun showPlayer() {
        isShowingPlayer.value = true
    }
    fun closePlayer() {
        isShowingPlayer.value = false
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