package se.stadius.app.ui.component

import android.app.Activity
import android.content.Context
import android.net.Uri
import android.view.View
import se.stadius.app.features.player.PlaybackState

enum class MediaPlayerStatus {
    PLAYING,
    PAUSED,
    STOPPED,
    READY
}


interface MediaPlayerEventListener {
    fun onPlaybackStatusChange(status: PlaybackState);
    fun onPositionChange(pos: Long);
    abstract fun onDurationChange(duration: Long)
}

abstract class AbstractMediaPlayer(context : Context) : View(context) {
    var mediaPlayerEventListener : MediaPlayerEventListener? = null
    abstract fun play();
    abstract fun pause();
    abstract fun seekTo(pos: Long)
    abstract fun initialize(uri: Uri);
    fun addLifecycleObserver(view: View) {
       // (this.context as Activity).lifecycle.
    }
}