package se.stadius.app.features.player

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.NonNull
import androidx.core.os.bundleOf
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.preferencesDataStore
import androidx.preference.PreferenceManager
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import se.stadius.app.R
import java.lang.reflect.Array.getFloat
import java.util.prefs.Preferences

class YouTubePlayerFragment : VideoPlayerFragment() {
    private var youTubePlayerView: YouTubePlayerView? = null
    private var youTubePlayer: YouTubePlayer? = null
    private var position: Float = 0.00f
    override fun onPause() {
        super.onPause()
        val sharedPref = PreferenceManager.getDefaultSharedPreferences(
            requireContext()
        )
        val editor = sharedPref.edit()
        val uri = Uri.parse(requireArguments().getString(ARG_URI))

        editor.putFloat("youtube:$uri#position", position)
        editor.apply()

    }

    override fun onResume() {
        super.onResume()
        val sharedPref = PreferenceManager.getDefaultSharedPreferences(
            requireContext()
        )
        val uri = Uri.parse(requireArguments().getString(ARG_URI))

        position = sharedPref.getFloat("youtube:$uri#position", 0f)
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
    override fun play() {
        if (youTubePlayer != null) {
            youTubePlayer!!.play()
        }
    }

    override fun seekTo(pos: Long) {
        if (youTubePlayer != null) {
            youTubePlayer!!.seekTo(pos.toFloat())
            position = pos.toFloat()
        }
    }

    override fun pause() {
        if (youTubePlayer != null) {
            youTubePlayer!!.pause()
        }
    }

    override fun release() {
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        youTubePlayerView = inflater.inflate(R.layout.fragment_player_youtube, container, false) as YouTubePlayerView?

        youTubePlayerView!!.setOnClickListener { view ->
            listener!!.onClick(view)
            true
        }

        if (youTubePlayerView != null) {
            val sharedPref = PreferenceManager.getDefaultSharedPreferences(
                requireContext()
            )
            val uri = Uri.parse(requireArguments().getString(ARG_URI))

            position = sharedPref.getFloat("youtube:$uri#position", 0f)
            val iFramePlayerOptions: IFramePlayerOptions = IFramePlayerOptions.Builder()
                .controls(0)
                .build()
            youTubePlayerView!!.initialize(
                object : AbstractYouTubePlayerListener() {
                    override fun onReady(@NonNull youTubePlayer: YouTubePlayer) {
                        this@YouTubePlayerFragment.youTubePlayer = youTubePlayer
                        youTubePlayer.seekTo(position)
                        youTubePlayer.addListener(object: YouTubePlayerListener {
                            override fun onApiChange(youTubePlayer: YouTubePlayer) {
                            }


                            override fun onCurrentSecond(
                                youTubePlayer: YouTubePlayer,
                                second: Float
                            ) {
                                position = second
                                listener!!.onCurrentSecond(second)
                            }

                            override fun onError(
                                youTubePlayer: YouTubePlayer,
                                error: PlayerConstants.PlayerError
                            ) {
                            }

                            override fun onPlaybackQualityChange(
                                youTubePlayer: YouTubePlayer,
                                playbackQuality: PlayerConstants.PlaybackQuality
                            ) {
                            }

                            override fun onPlaybackRateChange(
                                youTubePlayer: YouTubePlayer,
                                playbackRate: PlayerConstants.PlaybackRate
                            ) {
                            }

                            override fun onReady(youTubePlayer: YouTubePlayer) {
                                listener!!.onLoadingChanged(false)
                            }

                            override fun onStateChange(
                                youTubePlayer: YouTubePlayer,
                                state: PlayerConstants.PlayerState
                            ) {
                                val playerState = when (state) {
                                    PlayerConstants.PlayerState.PLAYING -> PlaybackState.PLAYING
                                    PlayerConstants.PlayerState.UNSTARTED -> PlaybackState.UNSTARTED
                                    else -> PlaybackState.UNSTARTED
                                }
                                listener!!.onStateChange(playerState)
                            }

                            override fun onVideoDuration(
                                youTubePlayer: YouTubePlayer,
                                duration: Float
                            ) {
                                listener!!.onDurationChange(duration)
                            }

                            override fun onVideoId(youTubePlayer: YouTubePlayer, videoId: String) {

                            }

                            override fun onVideoLoadedFraction(
                                youTubePlayer: YouTubePlayer,
                                loadedFraction: Float
                            ) {
                            }

                        })
                        val uri = Uri.parse(requireArguments().getString(ARG_URI))
                        var videoId: String? = uri.getQueryParameter("v")
                        if (videoId == null) {
                            videoId = uri.pathSegments[uri.pathSegments.lastIndex]
                        }
                        if (videoId != null) {
                            youTubePlayer.loadVideo(videoId, 0f)
                        }
                    }
                },
                iFramePlayerOptions
            )
            lifecycle.addObserver(youTubePlayerView as YouTubePlayerView)

        }
        return youTubePlayerView
    }

}