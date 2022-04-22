package se.stadius.app.features.player

import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.ui.PlayerView
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import java.util.*

class YouTubePlayerFragment : Fragment() {
    private var backButton: ImageButton? = null
    private var player: SimpleExoPlayer? = null
    private var playerView: PlayerView? = null
    private var mediaSource: MediaSource? = null
    private var model: VideoPlayerViewModel = VideoPlayerViewModel()
    private var youTubePlayerView: YouTubePlayerView? = null
    private var playerControlsLayout: LinearLayout? = null
    private var playerControlsVisibilityTimer: Timer? = null
    private var exoRewindButton: ImageButton? = null
    private var exoForwardButton: ImageButton? = null
    private var exoPlayButton: ImageButton? = null
    private var exoPauseButton: ImageButton? = null
    private var youTubePlayer: YouTubePlayer? = null
    private var youTubePlayerSeekBar: SeekBar? = null
    private var isOverlayTimerActive: Boolean = false
    private var isSeeking: Boolean = false
    private var positionTextView: TextView? = null
    private var titleTextView: TextView? = null
    private var subTitleTextView: TextView? = null
}