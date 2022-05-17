package se.stadius.app.features.player

import android.annotation.SuppressLint
import android.media.session.PlaybackState
import android.util.Log
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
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
import se.stadius.app.ui.component.HTML5PlayerView
import se.stadius.app.ui.component.SegmentRow
import se.stadius.app.ui.component.WebImage
import se.stadius.app.utils.colorFromHTML
import se.stadius.app.utils.formatDuration
import se.stadius.app.utils.navigateStadiusUri
import se.stadius.features.player.PlayerControls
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
    val segments = playable.segments
    var isShowingControls = remember { false }

    GenericView(
        color = color,
        imageUrl = null,
        height = 300f,
        colorScheme = null
    ) {
        if (playable.visual != null) {
            Box(modifier = Modifier.fillMaxSize(1f)) {
                if (playable.visual!!.contentType == "text/html") {
                    HTML5CanvasObjectView(
                        navController,
                        playable.visualObject!!,
                        modifier = Modifier
                            .fillMaxSize(1f)
                            .clickable {
                                isShowingControls = true
                            }
                    )
                }
                if (isShowingControls) {
                    Column(
                        modifier= Modifier
                            .fillMaxSize(1f)
                            .background(Color(0f, 0f, 0f, 0.5f)),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        PlayerControls(
                            navController,
                            playable,
                            context,
                            foreColor,
                            playableContext,
                            position,
                            duration,
                            onSeeked,
                            segments,
                            onCreateSegmentClicked,
                            onSkipBack15,
                            onSkipForward15,
                            onTogglePlayPause,
                            playbackState
                        )
                    }

                }
            }
        } else {
            Row(
                modifier = Modifier.height(80.dp)
            ) {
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
                                    Box(
                                        modifier = Modifier.padding(3.dp)
                                    ) {
                                        if (currentSegment.url != null) {
                                            HTML5CanvasObjectView(
                                                navController,
                                                currentSegment.visualObject!!,
                                                modifier = Modifier
                                                    .fillMaxWidth(0.3f)
                                                    .aspectRatio(1f / 1f),
                                            )
                                        }
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier.padding(3.dp)
                                ) {
                                    if (playable.imageUrl != null) {
                                        WebImage(
                                            playable.imageUrl!!,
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
                            if (playable.imageUrl != null) {
                                WebImage(
                                    playable.imageUrl!!,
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
                var isShowingSegment : Boolean = false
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