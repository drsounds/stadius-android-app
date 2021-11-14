package se.stadius.app.features.player

import PlayerState
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.session.PlaybackState
import android.os.IBinder
import android.provider.Settings.Global.getString
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat.getSystemService
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.preference.PreferenceManager
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.R
import se.stadius.app.db
import se.stadius.app.models.Enclosure
import se.stadius.app.models.PlayerItem
import se.stadius.app.models.SavedObject
import se.stadius.app.service.AudioPlayerService
import java.util.*


class PlayerViewModel : ViewModel(), AudioManager.OnAudioFocusChangeListener {
    var context : Context? = null
    var playbackState : MutableLiveData<Int> = MutableLiveData(PlaybackState.STATE_NONE)
    var playerItem : MutableLiveData<PlayerItem?> = MutableLiveData(null)
    var position  : MutableLiveData<Long> = MutableLiveData(0)
    var startPosition : MutableLiveData<Long> = MutableLiveData(0)
    var duration : MutableLiveData<Long> = MutableLiveData(0)
    var color : MutableLiveData<Color> = MutableLiveData(Color.Gray)
    var audioPlayerServiceBinder by mutableStateOf<AudioPlayerService.LocalBinder?>(null)
    var audioPlayerService by mutableStateOf<AudioPlayerService?>(null)
    var bound by mutableStateOf(false)
    var isMiniPlayerHidden : MutableLiveData<Boolean> = MutableLiveData(false)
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
                }
            }
            if (playerItem.value != null) {
                audioPlayerService!!.load(playerItem.value!!)
            }
            bound = true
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
    fun saveState(pos : Long, duration: Long, context: Context) {
        val sharedPref = PreferenceManager.getDefaultSharedPreferences(context)

        with (sharedPref!!.edit()) {
            if (playerItem.value != null) {
                val gson = Gson()
                val playerState = PlayerState(
                    position = pos,
                    duration = duration,
                    item = playerItem.value!!
                )
                val json = gson.toJson(playerState)
                putString("stadius:player", json)
                putLong("${playerItem.value!!.uri}:position", pos)
                putLong("${playerItem.value!!.uri}:duration", duration)

                apply()
            }
        }
        if (db != null) {
            var savedObject = db!!.favoriteDao().getSavedObjectByUri(playerItem.value!!.uri)
            if (savedObject != null) {
                savedObject.position = pos
                savedObject.duration = duration
                db!!.favoriteDao().updateSavedObjects(savedObject)
            } else {
                savedObject = SavedObject(
                    name = playerItem.value!!.name,
                    description = "",
                    type = "episode",
                    imageUrl = playerItem.value!!.imageUrl!!,
                    position = pos,
                    duration = duration,
                    added = Date(),
                    pubDate = Date(),
                    parentId = playerItem.value!!.contextUri,
                    isFavorite = false,
                    isPlayLater = false,
                    number = 0,
                    uri = playerItem.value!!.uri
                )
                db!!.favoriteDao().insertAll(savedObject)
            }
        }
    }
    @DelicateCoroutinesApi
    fun loadPlayerItem(playerItem : PlayerItem, pos : Long, context : Context) {
        this.playerItem.value = playerItem
        val i = Intent(context, AudioPlayerService::class.java)
        this.context = context
        if (!bound) {
            context.bindService(i, connection, Context.BIND_AUTO_CREATE)
        }
        if (bound && audioPlayerService != null) {
            audioPlayerService!!.load(playerItem)
        }

    }
    fun playTrack(track : Enclosure?, context : Context, focus : Boolean = false) {
        this.playerItem.value = PlayerItem(
            name = track!!.episode!!.name!!,
            authorName = "",
            authorUri = "",
            uri = track.episode!!.uri!!,
            contextName =  track.episode!!.season!!.show!!.name!!,
            contextUri =  track.episode!!.season!!.show!!.name!!,
            imageUrl = track.episode!!.season!!.show!!.imageUrl!!,
            mediaUrl = track!!.url!!,
            mediaContentType = track!!.contentType
        )

        val i = Intent(context, AudioPlayerService::class.java)
        this.context = context
        if (!bound) {
            context.bindService(i, connection, Context.BIND_AUTO_CREATE)
        }
        if (audioPlayerService != null && playerItem.value != null) {
            audioPlayerService!!.load(playerItem.value)
            audioPlayerService!!.play()
            val sharedPref = PreferenceManager.getDefaultSharedPreferences(context)
            val position = sharedPref.getLong(playerItem.value!!.uri + ":position", 0)
            seekTo(position)

        }

    }
    fun focus() {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).run {
            setAudioAttributes(AudioAttributes.Builder().run {
                setUsage(AudioAttributes.USAGE_GAME)
                setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                build()
            })
            setAcceptsDelayedFocusGain(true)
            setOnAudioFocusChangeListener(this, handler)
            build()
        }
        val focusLock = Any()

        var playbackDelayed = false
        var playbackNowAuthorized = false

// requesting audio focus and processing the response
        val res = audioManager.requestAudioFocus(focusRequest)
        synchronized(focusLock) {
            playbackNowAuthorized = when (res) {
                AudioManager.AUDIOFOCUS_REQUEST_FAILED -> false
                AudioManager.AUDIOFOCUS_REQUEST_GRANTED -> {
                    playbackNow()
                    true
                }
                AudioManager.AUDIOFOCUS_REQUEST_DELAYED -> {
                    playbackDelayed = true
                    false
                }
                else -> false
            }
        }



    }
    // implementing OnAudioFocusChangeListener to react to focus changes
    override fun onAudioFocusChange(focusChange: Int) {
        when (focusChange) {
            AudioManager.AUDIOFOCUS_GAIN ->
                if (playbackDelayed || resumeOnFocusGain) {
                    synchronized(focusLock) {
                        playbackDelayed = false
                        resumeOnFocusGain = false
                    }
                    playbackNow()
                }
            AudioManager.AUDIOFOCUS_LOSS -> {
                synchronized(focusLock) {
                    resumeOnFocusGain = false
                    playbackDelayed = false
                }
                pausePlayback()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                synchronized(focusLock) {
                    // only resume if playback is being interrupted
                    resumeOnFocusGain = isPlaying()
                    playbackDelayed = false
                }
                pausePlayback()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                // ... pausing or ducking depends on your app
            }
        }
    }
    fun loadState(context: Context) {

        val sharedPref = PreferenceManager.getDefaultSharedPreferences(context)
        if (sharedPref != null) {
            val jsonPlayerState = sharedPref!!.getString("stadius:player", null)
            if (jsonPlayerState != null) {
                val gson = Gson()
                val playerState = gson.fromJson(jsonPlayerState, PlayerState::class.java)
                if (playerState != null) {
                    loadPlayerItem(playerState!!.item, playerState.position, context)
                    startPosition.value = playerState!!.position
                    position.value = playerState!!.position
                    duration.value = playerState!!.duration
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