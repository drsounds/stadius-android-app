package se.stadius.app.service

import android.app.Notification
import android.app.Service
import android.os.IBinder
import android.media.AudioManager.OnAudioFocusChangeListener
import android.media.MediaPlayer
import android.os.Binder
import se.stadius.app.models.Enclosure
import java.util.*
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.R
import android.app.Notification.MediaStyle
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import android.app.PendingIntent
import android.content.*
import android.net.Uri
import se.stadius.app.MainActivity
import android.media.session.PlaybackState.ACTION_PLAY

import android.media.session.PlaybackState.ACTION_PAUSE

import android.media.MediaDescription
import android.os.Bundle
import android.support.v4.media.session.MediaSessionCompat
import androidx.media.session.MediaButtonReceiver
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.ext.mediasession.MediaSessionConnector





class AudioPlayerService() : Service()  {
    override fun onCreate() {
        super.onCreate()

    }
    override fun onBind(intent: Intent?): IBinder? {
        return binder
    }

    private var mediaSessionCompat: MediaSessionCompat? = null
    private var mediaSessionExtras: Bundle? = null
    private var mediaSessionCompatToken: MediaSessionCompat.Token? = null
    private var playbackState: Int = 0
    private val binder = LocalBinder()
    var mediaPlayer : MediaPlayer? = null
    var timer : Timer? = null
    var track : Enclosure? = null
    var exoPlayer : ExoPlayer? = null
    var mediaItem : MediaItem? = null
    val noisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(context : Context?, intent : Intent?) {
            if (exoPlayer != null && exoPlayer!!.isPlaying) {
                exoPlayer!!.pause()
            }
        }
    }
    val mediaSessionCallback = object : MediaSessionCompat.Callback() {
        override fun onPlay() {
            super.onPlay()
        }

        override fun onPause() {
            super.onPause()
        }

        override fun onPlayFromMediaId(mediaId: String?, extras: Bundle?) {
            super.onPlayFromMediaId(mediaId, extras)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        MediaButtonReceiver.handleIntent(mediaSessionCompat!!, intent)
        return super.onStartCommand(intent, flags, startId)
    }
    fun load(track : Enclosure?) {
        this.track = track
        if (track != null) {
            mediaItem = MediaItem.fromUri(Uri.parse(track.url))
            mediaSessionCompat = MediaSessionCompat(this, packageName)
            mediaSessionCompatToken = mediaSessionCompat!!.sessionToken

            mediaSessionConnector = MediaSessionConnector(mediaSessionCompat!!)
            mediaSessionConnector!!.setPlayer(exoPlayer)
            mediaSessionCompat!!.isActive = true
            exoPlayer!!.setMediaItem(mediaItem!!)
            exoPlayer!!.prepare()
            exoPlayer!!.play()
            /*mediaPlayer = MediaPlayer.create(this, Uri.parse(track.url))
            mediaPlayer!!.start()
            playbackState = PlaybackState.STATE_PLAYING*/
            onPlaybackStateChange(PlaybackState.STATE_PLAYING, mediaPlayer!!.duration)
        }

    }
    var onPlaybackStateChange : (Int, Int) -> Unit = {
        a, b ->
    }
    var onPositionChanged : (Int, Int) -> Unit = {
        a, b ->
    }

    var mediaSessionConnector : MediaSessionConnector? = null
    init {

        exoPlayer = ExoPlayer.Builder(this).build()
        exoPlayer!!.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                onPlaybackStateChange(playbackState, exoPlayer!!.duration.toInt())


            }
        })
        onPlaybackStateChange(PlaybackState.STATE_NONE, mediaPlayer!!.duration)
        timer = Timer()
            timer!!.scheduleAtFixedRate(object : TimerTask() {
                override fun run() {
                    onPositionChanged(mediaPlayer!!.currentPosition, mediaPlayer!!.duration)
                }
            }, 0, 100)
    }

    /**
     * Class used for the client Binder.  Because we know this service always
     * runs in the same process as its clients, we don't need to deal with IPC.
     */
    inner class LocalBinder : Binder() {
        // Return this instance of LocalService so clients can call public methods
        fun getService(): AudioPlayerService = this@AudioPlayerService
    }

    fun getPosition(): Int {
        return if (mediaPlayer != null) {
            mediaPlayer!!.currentPosition
        } else -1
    }

    fun getDuration(): Int {
        return if (mediaPlayer != null) {
            mediaPlayer!!.duration
        } else -1
    }
    fun stop() {
        mediaPlayer!!.stop()
        onPlaybackStateChange(PlaybackState.STATE_STOPPED, mediaPlayer!!.duration)
    }
    fun play() {
        mediaPlayer!!.start()
        onPlaybackStateChange(PlaybackState.STATE_PLAYING, mediaPlayer!!.duration)
    }
    override fun startService(service: Intent?): ComponentName? {
        return super.startService(service)
    }

    fun seek(pos: Int) {
        mediaPlayer!!.seekTo(pos)
    }

    fun resume() {
        play()
    }
    fun pause() {
        stop()
    }

    private val mAudioFocusChangeListener = OnAudioFocusChangeListener { }
}