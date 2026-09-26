package se.stadius.app.service

import android.app.Service
import android.os.IBinder
import android.media.AudioManager.OnAudioFocusChangeListener
import android.os.Binder
import java.util.*
import android.media.session.PlaybackState
import android.R
import android.app.PendingIntent
import android.content.*
import android.net.Uri
import se.stadius.app.MainActivity

import android.os.Bundle
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import androidx.core.app.NotificationManagerCompat
import androidx.media.app.NotificationCompat
import androidx.media.session.MediaButtonReceiver
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.ext.mediasession.MediaSessionConnector
import com.google.android.exoplayer2.source.DefaultMediaSourceFactory
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import android.app.NotificationManager

import android.app.NotificationChannel

import android.os.Build
import android.util.Log
import android.widget.Toast
import se.stadius.app.models.PlayableCreativeNode


class AudioPlayerService() : Service()  {
    override fun onCreate() {
        super.onCreate()
        exoPlayer = ExoPlayer.Builder(this).build()
        exoPlayer!!.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                onPlaybackStateChange(playbackState, exoPlayer!!.duration)


            }
        })
        onPlaybackStateChange(PlaybackState.STATE_NONE, exoPlayer!!.duration)
        timer = Timer()
        timer!!.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                GlobalScope.launch(Dispatchers.Main) {
                    onPositionChanged(exoPlayer!!.currentPosition, exoPlayer!!.duration)
                }
            }
        }, 0, 100)

    }

    override fun onDestroy() {
        super.onDestroy()
        if (exoPlayer != null) {
            exoPlayer!!.stop()
        }
    }
    override fun onBind(intent: Intent?): IBinder? {
        return binder
    }

    private var mediaSessionCompat: MediaSessionCompat? = null
    private var mediaSessionExtras: Bundle? = null
    private var mediaSessionCompatToken: MediaSessionCompat.Token? = null
    private var playbackState: Int = 0
    private val binder = LocalBinder()
    var timer : Timer? = null
    var track : PlayableCreativeNode? = null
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
    fun load(track : PlayableCreativeNode?) {
        this.track = track
        if (exoPlayer != null) {
            exoPlayer!!.stop()
        }
        if (track?.enclosure != null) {
            mediaItem = MediaItem.fromUri(Uri.parse(track.enclosure!!.url))
            mediaSessionCompat = MediaSessionCompat(this, packageName)
            mediaSessionCompat!!.setPlaybackState(
                PlaybackStateCompat.Builder()
                .setState(PlaybackStateCompat.STATE_NONE, 0, 1.0f).setActions(PlaybackStateCompat.ACTION_PLAY_PAUSE or PlaybackStateCompat.ACTION_SKIP_TO_NEXT or PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS).build())
            mediaSessionCompat!!.setFlags(MediaSessionCompat.FLAG_HANDLES_MEDIA_BUTTONS or MediaSessionCompat.FLAG_HANDLES_TRANSPORT_CONTROLS)
            mediaSessionCompatToken = mediaSessionCompat!!.sessionToken

            mediaSessionConnector = MediaSessionConnector(mediaSessionCompat!!)

            mediaSessionConnector!!.setPlayer(exoPlayer)
            mediaSessionCompat!!.isActive = true
            val httpHeaders = track.enclosure!!.httpHeaders
            if (httpHeaders.isNotEmpty()) {
                // A stream that needs extra headers (e.g. an OAuth Authorization
                // header - see SoundCloudStadiusService) can't play through the
                // default MediaItem path, which has no way to carry them.
                val dataSourceFactory = DefaultHttpDataSource.Factory().setDefaultRequestProperties(httpHeaders)
                val mediaSource = DefaultMediaSourceFactory(dataSourceFactory).createMediaSource(mediaItem!!)
                exoPlayer!!.setMediaSource(mediaSource)
            } else {
                exoPlayer!!.setMediaItem(mediaItem!!)
            }
            exoPlayer!!.prepare()
            onPlaybackStateChange(PlaybackState.STATE_PLAYING, exoPlayer!!.duration)
            // Create a MediaStyle object and supply your media session token to it.
            val token: MediaSessionCompat.Token = mediaSessionCompat!!.getSessionToken()
            val mediaStyle = NotificationCompat.MediaStyle().setMediaSession(token)

// Create a Notification which is styled by your MediaStyle object.
// This connects your media session to the media controls.
// Don't forget to include a small icon.
            //ons which your users can perform, such as pausing and skipping to the next track.
        /*    val pauseAction: Notification.Action = Notification.Action.Builder(
               R.drawable.ic_media_play, "Pause", pauseIntent
            ).build()*/
            val notificationManager = NotificationManagerCompat.from(this)
// === Removed some obsoletes


// === Removed some obsoletes
            val notificationBuilder = androidx.core.app.NotificationCompat.Builder(this, "285555")
                .setStyle(mediaStyle)
                .setSmallIcon(R.drawable.ic_media_play)
            var pauseIntent : PendingIntent? = null
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                pauseIntent = PendingIntent.getActivity(
                    this,
                    28555,
                    Intent(
                        applicationContext, MainActivity::class.java
                    ),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                )
            } else {
                pauseIntent = PendingIntent.getActivity(
                    this,
                    28555,
                    Intent(
                        applicationContext, MainActivity::class.java
                    ),
                    PendingIntent.FLAG_UPDATE_CURRENT
                )
            }
// Specify any act
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channelId = "stadius"
                val channel = NotificationChannel(
                    channelId,
                    "Channel human readable title",
                    NotificationManager.IMPORTANCE_HIGH
                )
                notificationManager.createNotificationChannel(channel)
                notificationBuilder.setChannelId(channelId)
            }
            val notification = notificationBuilder.build()
            notificationManager.notify(28, notification)

        } else {
            Toast.makeText(this, "Missing enclosure or enclosure URL", Toast.LENGTH_LONG).show()
        }

    }
    var onPlaybackStateChange : (Int, Long) -> Unit = {
        a, b ->
    }
    var onPositionChanged : (Long, Long) -> Unit = {
        a, b ->
    }

    var mediaSessionConnector : MediaSessionConnector? = null
    init {


    }

    /**
     * Class used for the client Binder.  Because we know this service always
     * runs in the same process as its clients, we don't need to deal with IPC.
     */
    inner class LocalBinder : Binder() {
        // Return this instance of LocalService so clients can call public methods
        fun getService(): AudioPlayerService = this@AudioPlayerService
    }

    fun getPosition(): Long {
        return if (exoPlayer != null) {
            exoPlayer!!.currentPosition
        } else -1
    }

    fun isPlaying(): Boolean {
        return exoPlayer?.isPlaying == true
    }

    fun getDuration(): Long {
        return if (exoPlayer != null) {
            exoPlayer!!.duration
        } else -1
    }
    fun stop() {
        exoPlayer!!.stop()
        onPlaybackStateChange(PlaybackState.STATE_STOPPED, exoPlayer!!.duration)
    }
    fun play() {
        exoPlayer!!.play()
        onPlaybackStateChange(PlaybackState.STATE_PLAYING, exoPlayer!!.duration)
    }
    override fun startService(service: Intent?): ComponentName? {
        return super.startService(service)
    }

    fun seek(pos: Long) {
        exoPlayer!!.seekTo(pos)
    }

    fun resume() {
        play()
    }
    fun pause() {
        exoPlayer!!.pause()
    }

    private val mAudioFocusChangeListener = OnAudioFocusChangeListener { }
}