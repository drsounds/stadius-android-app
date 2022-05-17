package se.stadius.app.ui.views

import android.annotation.SuppressLint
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
fun PlayerView(
    navController: NavController,
    playbackState: Int,
    duration: Long,
    position: Long,
    playable: Playable,
    playableContext: Node,
    color: Color,
    foreColor: Color,
    onTogglePlayPause : () -> Unit,
    onSeeked : (Long) -> Unit,
    onCreateSegmentClicked: (Long, Long, String) -> Unit,
    onSkipBack15 : () -> Unit,
    onSkipForward15 : () -> Unit,
    onVibrantPaletteReceived: (Palette?) -> Unit
) {
    var segmentListScrollState = rememberScrollState()
    val pagerState = rememberPagerState()
    val context = LocalContext.current
    var seekPosition by mutableStateOf(0.0f)
    var isSeeking by mutableStateOf(false)
    val segments = playable.segments
    val segmentName = remember { mutableStateOf("") }

    GenericView(
        color = color,
        imageUrl = null,
        height = 300f,
        colorScheme = null
    ) {
        if (playable.visual!= null) {
            Box(modifier = Modifier.fillMaxSize(1f)) {
                if (playable.visual!!.contentType == "text/html") {
                    HTML5CanvasObjectView(
                        navController,
                        playable.visualObject!!,
                        modifier = Modifier.fillMaxSize(1f)
                    )
                }
            }
        }
        Box(modifier = Modifier.fillMaxSize(1f)) {
            Row(
                modifier = Modifier.height(80.dp)
            ) {

            }
            var isShowingSegment = false

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                if (segments.count() > 1) {
                    var currentSegment: Segment? = null
                    for (segment in segments) {
                        if (position >= segment.position && position <= segment.position + segment.duration) {
                            currentSegment = segment
                        }
                        if (currentSegment != null) {
                            if (currentSegment.type == "html5") {

                            }
                        } else {
                            Box(
                                modifier = Modifier.padding(3.dp)
                            ) {
                                if (item.imageUrl != null) {
                                    WebImage(
                                        item.imageUrl!!,
                                        modifier = Modifier
                                            .fillMaxWidth(0.3f)
                                            .aspectRatio(1f / 1f),
                                        onVibrantPaletteReceived = { colors ->
                                            if (colors != null) {
                                                onVibrantPaletteReceived(colors)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.padding(13.dp)
                    ) {
                        if (item.imageUrl != null) {
                            WebImage(
                                item.imageUrl!!,
                                onVibrantPaletteReceived = { colors ->
                                    if (colors != null) {
                                        onVibrantPaletteReceived(colors)
                                    }
                                }
                            )
                        }
                    }
                }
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
                            item.contextUri,
                            context
                        )
                    }
                ) {
                    Text(
                        item.contextName,
                        modifier = Modifier
                            .padding(3.dp)
                            .clickable {
                                Log.v("contextUri", item.contextUri)
                                navigateStadiusUri(
                                    navController,
                                    item.contextUri,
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
            if (segments != null && segments.count() > 0) {
                Box(
                    modifier = Modifier.padding(10.dp)
                ) {
                    /*HorizontalPager(
                count =  segments.count(),
                state = pagerState,
                modifier = Modifier.fillMaxSize(1f)
            ) { page ->*/
                    for (segment in segments) {
                        if (segment.isVisual && position >= segment.position && position <= segment.position + segment.duration) {
                            SegmentView(
                                navController = navController,
                                segment = segment,
                                isCurrent = true,
                                onSegmentFinished = {},
                                modifier = Modifier
                                    .aspectRatio(1f / 1f)
                                    .fillMaxWidth(1f)
                            )
                            isShowingSegment = true
                        }
                    }
                    //}
                }
            }
        }
    }
}