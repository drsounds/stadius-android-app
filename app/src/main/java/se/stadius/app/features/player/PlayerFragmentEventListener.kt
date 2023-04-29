package se.stadius.app.features.player

import android.view.View
import com.google.android.exoplayer2.Player

interface PlayerFragmentEventListener {
    fun onPlayerLoaded()
    fun onPositionChanged(position: Float)
    fun onLoadingChanged(isLoading: Boolean)
    fun onIsPlayingChanged(isPlaying: Boolean)
    fun onCurrentSecond(pos: Float)
    fun onStateChange(state: PlaybackState)
    fun onDurationChange(duration: Float)
    fun onPositionDiscontinuity(
        oldPosition: Player.PositionInfo,
        newPosition: Player.PositionInfo,
        reason: Int
    )
    fun onClick(view: View)
}