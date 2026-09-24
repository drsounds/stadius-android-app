package se.stadius.app.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import getAccentColor
import se.stadius.app.service.StadiusServices

/**
 * A thin, full-width bar showing how much of something has been played:
 * the played part in the user's preferred primary (accent) color, the rest
 * in gray at 90 % transparency.
 */
@Composable
fun PlaybackProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 4.dp,
    color: Color = getAccentColor(),
    trackColor: Color = Color.Gray.copy(alpha = 0.1f)
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(color)
        )
    }
}

/**
 * [PlaybackProgressBar] for the item with the given URI, read live from the
 * local watch history - renders nothing if it has never been played. Meant
 * to be laid over the bottom edge of an episode's thumbnail/image.
 */
@Composable
fun WatchProgressBar(
    uri: String?,
    modifier: Modifier = Modifier,
    height: Dp = 4.dp,
    trackColor: Color = Color.Gray.copy(alpha = 0.1f)
) {
    if (uri.isNullOrEmpty()) return
    val context = LocalContext.current
    val flow = remember(uri) { StadiusServices.library(context).observeWatchHistory(uri) }
    val entry by flow.collectAsState(initial = null)
    val progress = entry?.progress ?: 0f
    if (progress > 0f) {
        PlaybackProgressBar(
            progress = progress,
            modifier = modifier,
            height = height,
            trackColor = trackColor
        )
    }
}
