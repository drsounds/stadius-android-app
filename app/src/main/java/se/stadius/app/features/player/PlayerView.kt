package se.stadius.app.features.player

import GenericDialog
import android.annotation.SuppressLint
import android.media.session.PlaybackState
import android.util.Log
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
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
import androidx.compose.ui.window.Dialog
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
import se.stadius.app.ui.component.*
import se.stadius.app.utils.colorFromHTML
import se.stadius.app.utils.formatDuration
import se.stadius.app.utils.navigateStadiusUri
import se.stadius.features.player.PlayerControls
import kotlin.time.Duration
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalMaterial3Api::class)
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
    item: PlayerItem,
    color: Color,
    foreColor: Color,
    onTogglePlayPause : () -> Unit,
    onSeeked : (Long) -> Unit,
    onCreateSegmentClicked: (Long, Long, String) -> Unit,
    onSkipBack15 : () -> Unit,
    onShareClicked: () -> Unit,
    onSkipForward15 : () -> Unit,
    onDismissRequest: () -> Unit,
    onVibrantPaletteReceived: (Palette?) -> Unit
) {
    var segmentListScrollState = rememberScrollState()
    val pagerState = rememberPagerState()
    val context = LocalContext.current
    var seekPosition by mutableStateOf(0.0f)
    val segments = item.playable!!.segments
//    var isShowingControls = remember { false }
    var isSeeking by mutableStateOf(false)
    var showCreateSegmentDialog by remember {
        mutableStateOf(false)
    }
    val segmentName = remember { mutableStateOf("") }

    GenericView(
        color = color,
        imageUrl = item.imageUrl,
        headerImageUrl = null,
        height = 300f,
        colorScheme = null,
        onShareClicked = {
            onShareClicked()
        },
        onBackClicked = {
            navController.popBackStack()
        }
    ) {
        var isShowingSegment = false

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            /*if (segments.isEmpty()) {
                Box(
                    modifier = Modifier.padding(13.dp)
                ) {
                    if (item.playable != null) {
                        if (item.playable!!.imageUrl != null) {
                            WebImage(
                                item.playable!!.imageUrl!!,
                                modifier=Modifier.fillMaxWidth(1f).aspectRatio(1f/1f),
                                onVibrantPaletteReceived = { colors ->
                                    if (colors != null) {
                                        onVibrantPaletteReceived(colors)
                                    }
                                }
                            )
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier.padding(3.dp)
                ) {
                    if (item.playable!!.imageUrl != null) {
                        WebImage(
                            item.playable!!.imageUrl!!,
                            modifier = Modifier.fillMaxWidth(0.3f).aspectRatio(1f / 1f),
                            onVibrantPaletteReceived = { colors ->
                                if (colors != null) {
                                    onVibrantPaletteReceived(colors)
                                }
                            }
                        )
                    }
                }
            }*/
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier= Modifier
                    .padding(horizontal = 13.dp)
                    .clickable {
                        navigateStadiusUri(
                            navController,
                            item.uri,
                            context
                        )
                    }
            ) {
                Text(
                    item.playable!!.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    modifier = Modifier
                        .padding(3.dp)
                        .clickable {
                            navigateStadiusUri(
                                navController,
                                item.uri,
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
                if (item.playable!!.belongsTo != null) {
                    Text(
                        item.playable!!.belongsTo!!.name,
                        modifier = Modifier
                            .padding(3.dp)
                            .clickable {
                                Log.v("contextUri", item.contextUri)
                                navigateStadiusUri(
                                    navController,
                                    item.playable!!.uri!!,
                                    context
                                )
                            },
                        color = foreColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (segments.isNotEmpty()) {
                Text("Segments", fontWeight=FontWeight.Bold, color=Color(1f, 1f, 1f, 0.3f), modifier=Modifier.padding(13.dp))
                Column {
                    for (segment in segments) {
                        var foreColor = contentColorFor(MaterialTheme.colorScheme.onSurface)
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
                            id = segment.slug,
                            onClick = { position ->
                                onSeeked(position)
                            }
                        )
                    }
                }
            }

            var pos : Float = 0.0f
            if (duration > 0 && position > 0) {
                pos = position.toFloat()
                if (isSeeking) {
                    pos = seekPosition.toFloat()
                }
            }
            if (showCreateSegmentDialog) {
                GenericDialog(onDismissRequest = {
                    showCreateSegmentDialog = false
                }) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(10.dp)
                    ) {
                        TextField(
                            value = segmentName.value,
                            onValueChange = { value: String ->
                                segmentName.value = value
                            },
                            placeholder = { Text(stringResource(R.string.segment_name)) },
                            modifier = Modifier.fillMaxWidth(0.8f)
                        )
                        FilledButton(
                            onClick = {
                                onCreateSegmentClicked(pos.toLong(), 1, segmentName.value)
                                showCreateSegmentDialog = false
                            },
                            label = stringResource(R.string.create_segment)
                        )
                    }
                }
            }
            if (pos > 0) {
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
            } else {
                Box(modifier = Modifier
                    .fillMaxWidth(1f)
                    .height(3.dp))
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier=Modifier.padding(horizontal=50.dp)

            ) {
                var pos : Float = 0.0f
                if (duration > 0 && position > 0) {
                    pos = position.toFloat()
                    if (isSeeking) {
                        pos = seekPosition.toFloat()
                    }
                }
                if (pos >= 0 && duration >= 0) {
                    LabelText(
                        text = formatDuration(position),
                        modifier=Modifier.padding(13.dp)
                    )
                    LabelText(
                        text = formatDuration(duration),
                        modifier=Modifier.padding(13.dp)
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                IconButton(
                    onClick = {
                        showCreateSegmentDialog = true
                        if (playbackState == PlaybackState.STATE_PLAYING) {
                            onTogglePlayPause()
                        }
                    }
                ) {
                    Icon(
                        tint = foreColor,
                        painter = painterResource(id = R.drawable.bookmark_add),
                        contentDescription = ""
                    )
                }
                IconButton(
                    onClick = {
                        onSkipBack15()
                    },
                ) {
                    Icon(
                        painter=painterResource(R.drawable.ic_skip_back_15),
                        "skip_back_15",
                        tint = foreColor,
                        modifier = Modifier.size(58.dp)
                    )
                }
                IconButton(
                    onClick = {
                        onTogglePlayPause()
                    },
                    modifier=Modifier.size(88.dp)
                ) {
                    if (playbackState == PlaybackState.STATE_PLAYING) {
                        Icon(
                            painter = painterResource(R.drawable.ic_pause),
                            "pause",
                            tint = foreColor,
                            modifier = Modifier.size(188.dp),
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
                        painter=painterResource(R.drawable.ic_skip_forward_15),
                        "skip_forward_15",
                        tint = foreColor,
                        modifier = Modifier.size(58.dp)
                    )
                }
                IconButton(
                    onClick = {
                        onShareClicked()
                    }
                ) {
                    Icon(
                        tint = foreColor,
                        painter = painterResource(id = R.drawable.ic_share),
                        contentDescription = ""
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