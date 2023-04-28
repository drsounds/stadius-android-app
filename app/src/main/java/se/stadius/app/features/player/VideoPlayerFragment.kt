package se.stadius.app.features.player

import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment

abstract class VideoPlayerFragment : Fragment() {
    protected var listener : PlayerFragmentEventListener? = null
    protected val uri: String = requireArguments().getString(VideoPlayerFragment.ARG_URI) ?: ""
    var duration: Long = 0
    var currentPosition : Long = 0
    abstract fun play()
    abstract fun seekTo(pos: Long)
    abstract fun pause()
    abstract fun release()

    companion object {
        // the name for the argument
        private const val ARG_URI = "uri"
        // Use this function to create instances of the fragment
        // and set the passed data as arguments
        fun newInstance(uri: String) = YouTubePlayerFragment().apply {
            arguments = bundleOf(
                ARG_URI to uri
            )
        }
    }
    fun addListener(value : PlayerFragmentEventListener) {
        listener = value
    }
}