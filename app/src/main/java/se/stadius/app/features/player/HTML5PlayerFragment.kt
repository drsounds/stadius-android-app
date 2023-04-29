package se.stadius.app.features.player

import android.net.Uri
import androidx.core.os.bundleOf

class HTML5PlayerFragment : VideoPlayerFragment() {
    override fun play() {

    }

    override fun seekTo(pos: Long) {
    }

    override fun pause() {
    }

    override fun release() {
    }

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

}