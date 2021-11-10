package se.stadius.app.service

import android.app.Notification
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.media.AudioManager

import android.content.ComponentName
import android.media.AudioManager.OnAudioFocusChangeListener
import android.media.MediaPlayer
import android.os.Binder
import androidx.core.content.ContextCompat
import se.stadius.app.models.Enclosure
import se.stadius.app.models.Episode
import java.util.*
import androidx.core.app.NotificationCompat

import android.app.NotificationManager

import android.app.NotificationChannel
import android.content.BroadcastReceiver
import android.content.Context
import android.media.session.MediaSession
import android.media.session.PlaybackState


class AudioPlayerService() : Service()  {
    override fun onBind(intent: Intent?): IBinder? {
        return binder
    }
    var mediaSession : MediaSession? = null
    private val binder = LocalBinder()
    var mediaPlayer : MediaPlayer? = null
    var timer : Timer? = null
    var track : Enclosure? = null
    fun load(track : Enclosure?) {
        this.track = track
        if (track != null) {
            mediaPlayer!!.setDataSource(track.url)
            mediaPlayer!!.prepare()
            mediaPlayer!!.start()
            onPlaybackStateChanged(PlaybackState.STATE_PLAYING)
        }

    }
    var onPlaybackStateChanged : (Int) -> Unit = {}
    var onPositionChanged : (Int) -> Unit = {

    }
    private var notification : Notification? = null
    override fun onCreate() {
        super.onCreate()
    }

    init {
        mediaPlayer = MediaPlayer()
        mediaPlayer!!.setOnCompletionListener {

        }
        onPlaybackStateChanged(PlaybackState.STATE_NONE)
        timer = Timer()
            timer!!.scheduleAtFixedRate(object : TimerTask() {
                override fun run() {
                    onPositionChanged(mediaPlayer!!.currentPosition)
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
        onPlaybackStateChanged(PlaybackState.STATE_STOPPED)
    }
    fun play() {
        mediaPlayer!!.start()
        onPlaybackStateChanged(PlaybackState.STATE_PLAYING)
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