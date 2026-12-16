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
import com.google.android.exoplayer2.C
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.audio.AudioAttributes
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.ext.mediasession.MediaSessionConnector
import com.google.android.exoplayer2.util.MimeTypes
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
        exoPlayer = ExoPlayer.Builder(this)
            // Takes audio focus, so a video started elsewhere in the app (or another app) pauses it,
            // and pauses when headphones are unplugged.
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.CONTENT_TYPE_SPEECH)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .build()
        exoPlayer!!.addListener(object : Player.Listener {
            // Reports PlaybackState constants (not ExoPlayer's own STATE_* values, which overlap
            // them): playing while the player wants to play (buffering included, like Spotify's
            // pause button), paused otherwise, stopped once the episode ended.
            override fun onPlaybackStateChanged(playbackState: Int) {
                reportState()
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                reportState()
            }
        })
        onPlaybackStateChange(PlaybackState.STATE_NONE, exoPlayer!!.duration)
        timer = Timer()
        timer!!.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                GlobalScope.launch(Dispatchers.Main) {
                    val player = exoPlayer ?: return@launch
                    onPositionChanged(player.currentPosition, player.duration)
                }
            }
        }, 0, 100)

    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
        mediaSessionCompat?.release()
        exoPlayer?.release()
        exoPlayer = null
    }

    private fun reportState() {
        val player = exoPlayer ?: return
        val state = when {
            player.playbackState == Player.STATE_ENDED -> PlaybackState.STATE_STOPPED
            player.playbackState == Player.STATE_IDLE && !player.playWhenReady -> PlaybackState.STATE_NONE
            player.playWhenReady -> PlaybackState.STATE_PLAYING
            else -> PlaybackState.STATE_PAUSED
        }
        onPlaybackStateChange(state, player.duration)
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
        mediaSessionCompat?.let { MediaButtonReceiver.handleIntent(it, intent) }
        return super.onStartCommand(intent, flags, startId)
    }
    fun load(track : PlayableCreativeNode?) {
        this.track = track
        if (exoPlayer != null) {
            exoPlayer!!.stop()
        }
        if (track?.enclosure != null) {
            val enclosure = track.enclosure!!
            mediaItem = MediaItem.Builder()
                .setUri(Uri.parse(enclosure.url))
                // Mux's audio-only streams are HLS (audio/hls); say so in case the URL doesn't end in .m3u8.
                .apply {
                    if (enclosure.contentType.endsWith("/hls") || enclosure.url.contains(".m3u8")) {
                        setMimeType(MimeTypes.APPLICATION_M3U8)
                    }
                }
                .build()
            // One media session at a time: the previous episode's is let go.
            mediaSessionConnector?.setPlayer(null)
            mediaSessionCompat?.release()
            mediaSessionCompat = MediaSessionCompat(this, packageName)
            mediaSessionCompat!!.setPlaybackState(
                PlaybackStateCompat.Builder()
                .setState(PlaybackStateCompat.STATE_NONE, 0, 1.0f).setActions(PlaybackStateCompat.ACTION_PLAY_PAUSE or PlaybackStateCompat.ACTION_SKIP_TO_NEXT or PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS).build())
            mediaSessionCompat!!.setFlags(MediaSessionCompat.FLAG_HANDLES_MEDIA_BUTTONS or MediaSessionCompat.FLAG_HANDLES_TRANSPORT_CONTROLS)
            mediaSessionCompatToken = mediaSessionCompat!!.sessionToken

            mediaSessionConnector = MediaSessionConnector(mediaSessionCompat!!)

            mediaSessionConnector!!.setPlayer(exoPlayer)
            mediaSessionCompat!!.isActive = true
            exoPlayer!!.setMediaItem(mediaItem!!)
            // Loaded paused: play() starts it (a restored episode waits for the user).
            exoPlayer!!.playWhenReady = false
            exoPlayer!!.prepare()
            reportState()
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
                .setSmallIcon(se.stadius.app.R.drawable.ic_notification_status)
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
        val player = exoPlayer ?: return
        player.playWhenReady = false
        player.stop()
        onPlaybackStateChange(PlaybackState.STATE_STOPPED, player.duration)
    }
    fun play() {
        val player = exoPlayer ?: return
        // After the end or a stop, playing again starts over (from the start, or where play() callers seek).
        if (player.playbackState == Player.STATE_ENDED) player.seekTo(0)
        if (player.playbackState == Player.STATE_IDLE && player.currentMediaItem != null) player.prepare()
        player.play()
        onPlaybackStateChange(PlaybackState.STATE_PLAYING, player.duration)
    }
    override fun startService(service: Intent?): ComponentName? {
        return super.startService(service)
    }

    fun seek(pos: Long) {
        exoPlayer?.seekTo(pos.coerceAtLeast(0))
    }

    fun resume() {
        play()
    }
    fun pause() {
        exoPlayer?.pause()
    }

    private val mAudioFocusChangeListener = OnAudioFocusChangeListener { }
}