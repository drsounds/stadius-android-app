package se.stadius.app.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.media.AudioManager

import android.content.ComponentName
import android.media.AudioManager.OnAudioFocusChangeListener
import android.media.MediaPlayer
import android.os.Binder
import se.stadius.app.models.Enclosure
import se.stadius.app.models.Episode
import java.util.*


class AudioPlayerService() : Service() {
    override fun onBind(intent: Intent?): IBinder? {
        return binder
    }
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
        }

    }

    init {
        mediaPlayer = MediaPlayer()
        mediaPlayer!!.setOnCompletionListener {

        }
        timer = Timer()
            timer!!.scheduleAtFixedRate(object : TimerTask() {
                override fun run() {
                    val intent = Intent("com.stadius.player.POSITION_CHANGED")
                    this@AudioPlayerService.sendBroadcast(intent)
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
    }
    fun play() {
        mediaPlayer!!.start()
    }
    override fun startService(service: Intent?): ComponentName? {
        return super.startService(service)
    }

    fun seek(pos: Int) {
        mediaPlayer!!.seekTo(pos)
    }

    private val mAudioFocusChangeListener = OnAudioFocusChangeListener { }
}