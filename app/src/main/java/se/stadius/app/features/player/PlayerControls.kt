package se.stadius.features.player

import android.annotation.SuppressLint
import android.content.Context
import android.media.session.PlaybackState
import android.util.Log
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.Button
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.rememberPagerState
import se.stadius.app.AppState
import se.stadius.app.R
import se.stadius.app.features.storylet.HTML5CanvasObjectView
import se.stadius.app.features.storylet.SegmentView
import se.stadius.app.models.*
import se.stadius.app.playerViewModel
import se.stadius.app.ui.component.GenericView
import se.stadius.app.ui.component.SegmentRow
import se.stadius.app.ui.component.WebImage
import se.stadius.app.utils.colorFromHTML
import se.stadius.app.utils.formatDuration
import se.stadius.app.utils.navigateStadiusUri
import kotlin.time.Duration
import kotlin.time.ExperimentalTime

@ExperimentalTime
@ExperimentalAnimationApi
@ExperimentalPagerApi
@ExperimentalCoilApi
@SuppressLint("UnrememberedMutableState")
@Composable
fun PlayerControls(
    navController: NavController,
    playable: Playable,
    context: Context,
    foreColor: Color,
    playableContext: Entity,
    position: Long,
    duration: Long,
    onSeeked: (Long) -> Unit,
    segments: List<Segment>,
    onCreateSegmentClicked:(Long, Long, String) -> Unit,
    onSkipBack15: () -> Unit,
    onSkipForward15: () -> Unit,
    onTogglePlayPause: () -> Unit,
    playbackState: Int
) {
    val segmentName = remember { mutableStateOf("") }
    var seekPosition by mutableStateOf(0.0f)
    var isSeeking by mutableStateOf(false)
    Row(
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .padding(horizontal = 13.dp)
            .clickable {
                navigateStadiusUri(
                    navController,
                    playable.uri!!,
                    context
                )
            }
    ) {
        Text(
            playable.name,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            modifier = Modifier
                .padding(3.dp)
                .clickable {
                    navigateStadiusUri(
                        navController,
                        playable.uri!!,
                        context
                    )
                },
            color = foreColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
    Row(
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.clickable {
            navigateStadiusUri(
                navController,
                playableContext.uri!!,
                context
            )
        }
    ) {
        Text(
            playableContext.name,
            modifier = Modifier
                .padding(3.dp)
                .clickable {
                    Log.v("contextUri", playableContext.uri!!)
                    navigateStadiusUri(
                        navController,
                        playableContext.uri!!,
                        context
                    )
                },
            color = foreColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
    if (segments != null && segments.count() > 0) {
        Text(
            "Segments",
            fontWeight = FontWeight.Bold,
            color = Color(1f, 1f, 1f, 0.3f),
            modifier = Modifier.padding(13.dp)
        )
        Column {
            for (segment in segments) {
                var foreColor = Color.White
                if (position >= segment.position && position <= segment.position + segment.duration) {
                    foreColor = Color.Green
                }
                SegmentRow(
                    navController = navController,
                    name = segment.name,
                    imageUrl = segment.imageUrl,
                    color = foreColor,
                    description = segment.description,
                    position = segment.position,
                    duration = segment.duration,
                    id = segment.id,
                    onClick = { position ->
                        onSeeked(position)
                    }
                )
            }
        }
    }

    var pos: Float = 0.0f
    if (duration > 0 && position > 0) {
        pos = position.toFloat()
        if (isSeeking) {
            pos = seekPosition.toFloat()
        }
    }
    if (pos > 0 && duration >= 0) {
        Slider(
            value = pos,
            valueRange = 0f..duration.toFloat(),

            onValueChange = { value: Float ->
                seekPosition = value
                isSeeking = true

            },
            onValueChangeFinished = {
                onSeeked((seekPosition).toLong())
                isSeeking = false
            },
            colors = SliderDefaults.colors(
                thumbColor = foreColor,
                activeTrackColor = foreColor
            )
        )
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.padding(horizontal = 50.dp)
    ) {
        TextField(
            value = segmentName.value,
            onValueChange = { value: String ->
                segmentName.value = value
            },
            placeholder = { Text(stringResource(R.string.segment_name)) },
            modifier = Modifier.fillMaxWidth(0.8f)
        )
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.padding(horizontal = 50.dp)
    ) {
        Button(onClick = {
            onCreateSegmentClicked(pos.toLong(), 1, segmentName.value)
        }) {
            Text(stringResource(R.string.create_segment))
        }
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.padding(horizontal = 50.dp)

    ) {

        if (pos >= 0 && duration >= 0) {
            Text(
                formatDuration(position),
                modifier = Modifier.padding(13.dp)
            )
            Text(
                formatDuration(duration),
                modifier = Modifier.padding(13.dp)
            )
        }
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        IconButton(
            onClick = {
                onSkipBack15()
            },
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_skip_back_15),
                "skip_back_15",
                tint = foreColor,
                modifier = Modifier.size(128.dp)
            )
        }
        IconButton(
            onClick = {
                onTogglePlayPause()
            },
            modifier = Modifier.size(88.dp)
        ) {
            if (playbackState == PlaybackState.STATE_PLAYING) {
                Icon(
                    painter = painterResource(R.drawable.ic_pause),
                    "pause",
                    tint = foreColor,
                    modifier = Modifier.size(388.dp),
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_play),
                    "play",
                    tint = foreColor,
                    modifier = Modifier.size(188.dp),
                )
            }
        }
        IconButton(
            onClick = {
                onSkipForward15()
            },
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_skip_forward_15),
                "skip_forward_15",
                tint = foreColor,
                modifier = Modifier.size(128.dp)
            )
        }
    }
}