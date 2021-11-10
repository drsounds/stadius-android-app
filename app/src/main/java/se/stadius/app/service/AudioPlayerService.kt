package se.stadius.app.service

import android.app.Notification
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.content.ComponentName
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
import android.content.Context
import android.net.Uri
import se.stadius.app.MainActivity
import android.media.session.PlaybackState.ACTION_PLAY

import android.media.session.PlaybackState.ACTION_PAUSE

import android.content.IntentFilter
import android.media.MediaDescription
import android.os.Bundle





class AudioPlayerService() : Service()  {
    override fun onCreate() {
        super.onCreate()
        mediaSession = MediaSession(this, "MusicService")
        mediaSession!!.setCallback(MediaSessionCallback)
        mediaSession!!.setFlags(MediaSession.FLAG_HANDLES_MEDIA_BUTTONS or MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS)
        mediaSessionToken = mediaSession!!.sessionToken
        val notification = createNotification()
        if (notification != null) {
            startForeground(285555, notification)
        }
    }
    override fun onBind(intent: Intent?): IBinder? {
        return binder
    }

    private lateinit var mediaSessionExtras: Bundle
    private var mediaSessionToken: MediaSession.Token? = null
    private var playbackState: Int = 0
    private val binder = LocalBinder()
    var mediaPlayer : MediaPlayer? = null
    var timer : Timer? = null
    var track : Enclosure? = null
    fun load(track : Enclosure?) {
        this.track = track
        if (track != null) {
            mediaPlayer = MediaPlayer.create(this, Uri.parse(track.url))
            mediaPlayer!!.start()
            playbackState = PlaybackState.STATE_PLAYING
            onPlaybackStateChange(PlaybackState.STATE_PLAYING, mediaPlayer!!.duration)
        }

    }
    var onPlaybackStateChange : (Int, Int) -> Unit = {
        a, b ->
    }
    var onPositionChanged : (Int, Int) -> Unit = {
        a, b ->
    }
    private fun addPlayPauseAction(builder: Notification.Builder) { 
    }
    private fun createNotification(): Notification? {
        if (track == null || playbackState == 0) {
            return null
        }
        val notificationBuilder = Notification.Builder(this)
        var playPauseButtonPosition = 0

        addPlayPauseAction(notificationBuilder)

        // If skip to next
        val description: MediaDescription = MediaDescription.Builder()
            .setDescription("")
            .setTitle(track!!.episode!!.name)
            .setIconUri(Uri.parse(track!!.episode!!.imageUrl!!))
            .setSubtitle(track!!.episode!!.season!!.show.name)
            .build()

        var fetchArtUrl: String? = null
        var art: Bitmap? = null
        if (description.iconUri != null) {
            // This sample assumes the iconUri will be a valid URL formatted String, but
            // it can actually be any valid Android Uri formatted String.
            // async fetch the album art icon
            val artUrl = description.iconUri.toString()
            if (art == null) {
                fetchArtUrl = artUrl
                // use a placeholder art while the remote art is being downloaded
                art = BitmapFactory.decodeResource(getResources(), R.drawable.alert_dark_frame)
            }
        }
        val i = Intent(this, MainActivity::class.java)
        val context: Context = applicationContext
        val intent = Intent(context, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            context, 99 /*request code*/,
            intent, PendingIntent.FLAG_UPDATE_CURRENT
        )
        mediaSession!!.setSessionActivity(pi)

        mediaSessionExtras = Bundle()
        mediaSession!!.setExtras(mediaSessionExtras)
        notificationBuilder
            .setStyle(
                MediaStyle()
                    .setShowActionsInCompactView(*intArrayOf(playPauseButtonPosition)) // show only play/pause in compact view
                    .setMediaSession(mediaSessionToken)
            )
            .setColor(0x888888)
            .setSmallIcon(R.drawable.sym_def_app_icon)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setUsesChronometer(true)
            .setContentIntent(pi) // Create an intent that would open the UI when user clicks the notification
            .setContentTitle(description.title)
            .setContentText(description.subtitle)
            .setLargeIcon(art)
        setNotificationPlaybackState(notificationBuilder)

        return notificationBuilder.build()
    }

    object MediaSessionCallback : MediaSession.Callback() {
        override fun onPlay() {
        }

        override fun onSkipToQueueItem(queueId: Long) {
        }

        override fun onSeekTo(position: Long) {

        }
    }

    private var mediaSession: MediaSession? = null
    private var notification : Notification? = null
    private fun setNotificationPlaybackState(builder: Notification.Builder) {
        if (playbackState == 0) {
            this.stopForeground(true)
            return
        }
        if (playbackState === PlaybackState.STATE_PLAYING
            && mediaPlayer!!.currentPosition >= 0
        ) {
            builder.setWhen(System.currentTimeMillis() -  mediaPlayer!!.currentPosition)
                .setShowWhen(true).setUsesChronometer(true)
        } else {
            builder.setWhen(0).setShowWhen(false).setUsesChronometer(false)
        }

        // Make sure that the notification can be dismissed by the user when we are not playing:
        builder.setOngoing(playbackState === PlaybackState.STATE_PLAYING)
    }
    init {
        mediaPlayer = MediaPlayer()
        mediaPlayer!!.setOnCompletionListener {

        }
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