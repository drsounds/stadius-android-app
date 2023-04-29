package se.stadius.app.features.player

import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment

abstract class VideoPlayerFragment : Fragment() {
    protected var listener : PlayerFragmentEventListener? = null
    var duration: Long = 0
    var currentPosition : Long = 0
    abstract fun play()
    abstract fun seekTo(pos: Long)
    abstract fun pause()
    abstract fun release()

    fun addListener(value : PlayerFragmentEventListener) {
        listener = value
    }
}