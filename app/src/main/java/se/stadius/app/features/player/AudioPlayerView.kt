package se.stadius.app.features.player

import android.media.session.PlaybackState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.R
import se.stadius.app.models.PlayerItem
import se.stadius.app.ui.component.SegmentRow
import se.stadius.app.ui.component.WebImage
import se.stadius.app.utils.formatDuration
import se.stadius.app.utils.navigateStadiusUri

private val PlayerBackground = Color(0xFF121212)
private val SecondaryText = Color.White.copy(alpha = 0.7f)

/**
 * The full-size audio player, like Spotify's: "Playing from" the show at the top, the artwork,
 * the title and show, a thin seek bar with the times, and skip back 15 s, play/pause and skip
 * forward 15 s. The background is tinted from the artwork. Opened from the mini player.
 */
@OptIn(ExperimentalMaterial3Api::class)
@ExperimentalCoilApi
@Composable
fun AudioPlayerView(
    navController: NavController,
    playbackState: Int,
    duration: Long,
    position: Long,
    item: PlayerItem,
    color: Color,
    onTogglePlayPause: () -> Unit,
    onSeeked: (Long) -> Unit,
    onSkipBack: () -> Unit,
    onSkipForward: () -> Unit,
    onShareClicked: () -> Unit,
    onDismissRequest: () -> Unit,
    onVibrantPaletteReceived: (Palette?) -> Unit
) {
    val context = LocalContext.current
    val isPlaying = playbackState == PlaybackState.STATE_PLAYING
    val showName = item.context?.name?.takeIf { it.isNotBlank() }
    var seekPosition by remember { mutableFloatStateOf(0f) }
    var isSeeking by remember { mutableStateOf(false) }

    // Opens [uri] behind the player and closes it, so the page shows.
    fun open(uri: String) {
        onDismissRequest()
        navigateStadiusUri(navController, uri, context)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(color, PlayerBackground)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                IconButton(onClick = onDismissRequest) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_down),
                        contentDescription = stringResource(R.string.audio_player_close),
                        tint = Color.White
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    if (showName != null) {
                        Text(
                            text = stringResource(R.string.audio_player_playing_from).uppercase(),
                            color = SecondaryText,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            maxLines = 1
                        )
                        Text(
                            text = showName,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable { item.context?.uri?.let { open(it) } }
                        )
                    }
                }
                IconButton(onClick = onShareClicked) {
                    Icon(
                        painter = painterResource(R.drawable.ic_share),
                        contentDescription = stringResource(R.string.audio_player_share),
                        tint = Color.White
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            WebImage(
                url = item.imageUrl,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp)),
                onVibrantPaletteReceived = onVibrantPaletteReceived
            )
            Spacer(Modifier.height(32.dp))

            Text(
                text = item.name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable { open(item.uri) }
            )
            if (showName != null) {
                Text(
                    text = showName,
                    color = SecondaryText,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clickable { item.context?.uri?.let { open(it) } }
                )
            }

            Spacer(Modifier.height(20.dp))
            val hasDuration = duration > 0
            val shown = if (isSeeking) seekPosition else position.coerceIn(0, duration.coerceAtLeast(0)).toFloat()
            val range = 0f..(if (hasDuration) duration.toFloat() else 1f)
            Slider(
                value = if (hasDuration) shown else 0f,
                valueRange = range,
                enabled = hasDuration,
                onValueChange = { value ->
                    seekPosition = value
                    isSeeking = true
                },
                onValueChangeFinished = {
                    onSeeked(seekPosition.toLong())
                    isSeeking = false
                },
                thumb = {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                },
                track = { state ->
                    val span = state.valueRange.endInclusive - state.valueRange.start
                    val fraction = if (span > 0f) ((state.value - state.valueRange.start) / span).coerceIn(0f, 1f) else 0f
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White.copy(alpha = 0.3f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction)
                                .fillMaxHeight()
                                .background(Color.White)
                        )
                    }
                },
                modifier = Modifier.height(24.dp)
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = formatDuration(shown.toLong()),
                    color = SecondaryText,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                if (hasDuration) {
                    Text(text = formatDuration(duration), color = SecondaryText, fontSize = 12.sp)
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onSkipBack, modifier = Modifier.size(56.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_skip_back_15),
                        contentDescription = stringResource(R.string.audio_player_skip_back),
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable { onTogglePlayPause() }
                ) {
                    Icon(
                        painter = painterResource(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play),
                        contentDescription = stringResource(if (isPlaying) R.string.pause else R.string.play),
                        tint = Color.Black,
                        modifier = Modifier.size(36.dp)
                    )
                }
                IconButton(onClick = onSkipForward, modifier = Modifier.size(56.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_skip_forward_15),
                        contentDescription = stringResource(R.string.audio_player_skip_forward),
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            // An episode's chapters (segments), when it has any: tap one to jump there.
            val segments = item.playable?.segments.orEmpty()
            if (segments.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                for (segment in segments) {
                    val isCurrent = position >= segment.position && position <= segment.position + segment.duration
                    SegmentRow(
                        navController = navController,
                        id = segment.slug,
                        name = segment.name,
                        description = segment.description,
                        imageUrl = segment.imageUrl,
                        position = segment.position,
                        duration = segment.duration,
                        color = if (isCurrent) Color.White else SecondaryText,
                        onClick = { onSeeked(it) }
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
