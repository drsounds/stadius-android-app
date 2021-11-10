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
import android.media.session.PlaybackState.ACTION_PLAY

import android.media.session.PlaybackState.ACTION_PAUSE

import android.content.IntentFilter
import android.R
import android.app.Notification.MediaStyle

import android.graphics.BitmapFactory

import android.graphics.Bitmap

import android.media.MediaDescription
import android.app.PendingIntent











class AudioPlayerService() : Service()  {
    override fun onBind(intent: Intent?): IBinder? {
        return binder
    }

    private var playbackState: Int = 0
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
            playbackState = PlaybackState.STATE_PLAYING
            onPlaybackStateChanged(PlaybackState.STATE_PLAYING)
        }

    }
    var onPlaybackStateChanged : (Int) -> Unit = {}
    var onPositionChanged : (Int) -> Unit = {

    }
    private fun addPlayPauseAction(builder: Notification.Builder) {
        val label: String
        val icon: Int
        val intent: PendingIntent
        if (playbackState === PlaybackState.STATE_PLAYING) {
            label = getString(R.string.label_pause)
            icon = R.drawable.ic_pause_green
            intent = mPauseIntent
        } else {
            label = mService.getString(R.string.label_play)
            icon = R.drawable.ic_play_gray
            intent = mPlayIntent
        }
        builder.addAction(Notification.Action(icon, label, intent))
    }
    private fun createNotification(): Notification? {
        if (track == null || playbackSTate == 0) {
            return null
        }
        val notificationBuilder = Notification.Builder(mService)
        var playPauseButtonPosition = 0

        // If skip to previous action is enabled
        if (false) {
            notificationBuilder.addAction(
                R.drawable.ic_prev_gray,
                mService.getString(R.string.label_previous), mPreviousIntent
            )

            // If there is a "skip to previous" button, the play/pause button will
            // be the second one. We need to keep track of it, because the MediaStyle notification
            // requires to specify the index of the buttons (actions) that should be visible
            // when in compact view.
            playPauseButtonPosition = 1
        }
        addPlayPauseAction(notificationBuilder)

        // If skip to next action is enabled
        if (false) {
            notificationBuilder.addAction(
                R.drawable.ic_next_gray,
                mService.getString(R.string.label_next), mNextIntent
            )
        }
        val description: MediaDescription = MediaDescription.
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
        notificationBuilder
            .setStyle(
                MediaStyle()
                    .setShowActionsInCompactView(*intArrayOf(playPauseButtonPosition)) // show only play/pause in compact view
                    .setMediaSession(mSessionToken)
            )
            .setColor(mNotificationColor)
            .setSmallIcon(R.drawable.ic_notification)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setUsesChronometer(true)
            .setContentIntent(createContentIntent(description)) // Create an intent that would open the UI when user clicks the notification
            .setContentTitle(description.title)
            .setContentText(description.subtitle)
            .setLargeIcon(art)
        setNotificationPlaybackState(notificationBuilder)
        fetchArtUrl?.let { fetchBitmapFromURLAsync(it, notificationBuilder) }
        return notificationBuilder.build()
    }
    private var notification : Notification? = null
    override fun onCreate() {
        super.onCreate()
        val notification: Notification = createNotification()
        if (notification != null) {
            mController.registerCallback(mCb)
            val filter = IntentFilter()
            filter.addAction(ACTION_NEXT)
            filter.addAction(ACTION_PAUSE)
            filter.addAction(ACTION_PLAY)
            filter.addAction(ACTION_PREV)
            mService.registerReceiver(this, filter)
            mService.startForeground(NOTIFICATION_ID, notification)
            mStarted = true
        }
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