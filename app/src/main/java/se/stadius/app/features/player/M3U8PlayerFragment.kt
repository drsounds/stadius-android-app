package se.stadius.app.features.player

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.metadata.Metadata
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.hls.HlsMediaSource
import com.google.android.exoplayer2.ui.PlayerView
import com.google.android.exoplayer2.upstream.DataSource
import com.google.android.exoplayer2.upstream.DefaultBandwidthMeter
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory
import com.google.android.exoplayer2.util.Util
import se.stadius.app.R
import java.util.*

class M3U8PlayerFragment : VideoPlayerFragment() {
    private var player: SimpleExoPlayer? = null
    private var mediaSource: HlsMediaSource? = null
    private var playerView: PlayerView? = null

    companion object {
        // the name for the argument
        private const val ARG_URI = "uri"
        // Use this function to create instances of the fragment
        // and set the passed data as arguments
        fun newInstance(uri: String) = M3U8PlayerFragment().apply {
            arguments = bundleOf(
                ARG_URI to uri
            )
        }
    }
    override fun play() {
        if (player != null) {
            player!!.play()
        }
    }

    override fun seekTo(pos: Long) {
        if (player != null) {
            player!!.seekTo(pos)
        }
    }

    override fun pause() {
        if (player != null) {
            player!!.pause()
        }
    }

    override fun release() {
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        playerView = inflater.inflate(R.layout.fragment_player_m3u8, container, false) as PlayerView?
        playerView!!.player = SimpleExoPlayer.Builder(this.requireActivity()).build()
        val mediaItem = MediaItem.fromUri(
            Uri.parse(requireArguments().getString(ARG_URI))
        )
        var band_width_meter = DefaultBandwidthMeter()
        val dataSourceFactory: DataSource.Factory =
            DefaultDataSourceFactory(requireContext(), Util.getUserAgent(requireContext(), "Skyloft"), band_width_meter)
        mediaSource = HlsMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem)
        player!!.prepare(mediaSource as MediaSource)
        player!!.playWhenReady = true

        player!!.addListener(object: Player.Listener {
            override fun onMetadata(metadata: Metadata) {
            }
            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int
            ) {
                super.onPositionDiscontinuity(oldPosition, newPosition, reason)
                listener!!.onPositionDiscontinuity(
                    oldPosition,
                    newPosition,
                    reason
                )
            }
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                onIsPlayingChanged(isPlaying)
            }
        })
        return playerView
    }
}