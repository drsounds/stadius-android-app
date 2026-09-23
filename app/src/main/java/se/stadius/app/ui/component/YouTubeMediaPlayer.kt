package se.stadius.app.ui.component

import android.content.Context
import android.net.Uri
import androidx.annotation.NonNull
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import se.stadius.app.features.player.PlaybackState

class YouTubeMediaPlayer(context: Context) : AbstractMediaPlayer(context) {
    var youTubePlayerView : YouTubePlayerView? = null
    var youTubePlayer : YouTubePlayer? = null
    override fun play() {
        if (youTubePlayer != null) {
            youTubePlayer!!.play()
        }
    }

    override fun pause() {
        if (youTubePlayer != null) {
            youTubePlayer!!.pause()
        }
    }

    override fun seekTo(pos: Long) {
        if (youTubePlayer != null) {
            youTubePlayer!!.seekTo(pos.toFloat())
        }
    }


    override fun initialize(uri: Uri) {
        if (youTubePlayerView != null) {
            val iFramePlayerOptions: IFramePlayerOptions = IFramePlayerOptions.Builder(context)
                .controls(0)
                .build()
            youTubePlayerView!!.initialize(
                object : AbstractYouTubePlayerListener() {
                    override fun onReady(@NonNull youTubePlayer: YouTubePlayer) {
                        this@YouTubeMediaPlayer.youTubePlayer = youTubePlayer
                        youTubePlayer.addListener(object: YouTubePlayerListener {
                            override fun onApiChange(youTubePlayer: YouTubePlayer) {
                            }

                            override fun onCurrentSecond(
                                youTubePlayer: YouTubePlayer,
                                second: Float
                            ) {
                                if (mediaPlayerEventListener != null) {
                                    mediaPlayerEventListener!!.onPositionChange(second.toLong())
                                }
                            }

                            override fun onError(
                                youTubePlayer: YouTubePlayer,
                                error: PlayerConstants.PlayerError
                            ) {
                                TODO("Not yet implemented")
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
                            }

                            override fun onStateChange(
                                youTubePlayer: YouTubePlayer,
                                state: PlayerConstants.PlayerState
                            ) {
                                val playbackState = when (state) {
                                    PlayerConstants.PlayerState.PLAYING -> {
                                        PlaybackState.PLAYING
                                    }
                                    PlayerConstants.PlayerState.UNSTARTED -> {
                                        PlaybackState.UNSTARTED
                                    }
                                    else -> {
                                        PlaybackState.UNSTARTED
                                    }
                                }
                                if (mediaPlayerEventListener != null) {
                                    mediaPlayerEventListener!!.onPlaybackStatusChange(playbackState)
                                }
                            }

                            override fun onVideoDuration(
                                youTubePlayer: YouTubePlayer,
                                duration: Float
                            ) {
                                if (mediaPlayerEventListener != null) {
                                    mediaPlayerEventListener!!.onDurationChange(duration.toLong())
                                }
                            }

                            override fun onVideoId(youTubePlayer: YouTubePlayer, videoId: String) {

                            }

                            override fun onVideoLoadedFraction(
                                youTubePlayer: YouTubePlayer,
                                loadedFraction: Float
                            ) {
                            }

                        })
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
            addLifecycleObserver(youTubePlayerView as YouTubePlayerView)

        }
    }
}