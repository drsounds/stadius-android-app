package se.stadius.app.features.discover

import android.media.session.PlaybackState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collect
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import coil.compose.rememberImagePainter
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.VerticalPager
import com.google.accompanist.pager.rememberPagerState
import kotlinx.coroutines.InternalCoroutinesApi
import se.stadius.app.R
import se.stadius.app.models.Discover
import se.stadius.app.models.Episode
import se.stadius.app.ui.component.GenericView
import se.stadius.app.ui.component.WebImage
import se.stadius.app.utils.navigateStadiusUri

@ExperimentalCoilApi
@InternalCoroutinesApi
@ExperimentalPagerApi
@Composable
fun DiscoverView(
    navController: NavController,
    discover : Discover,
    onPageChanged : (Int, Episode) -> Unit,
    onTogglePlayPause: () -> Unit,
    playbackState: Int,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState()
    LaunchedEffect(pagerState) {
        // Collect from the a snapshotFlow reading the currentPage
        snapshotFlow { pagerState.currentPage }.collect { page ->
            onPageChanged(page, discover.episodes[page])
        }
    }
    VerticalPager(
        discover.episodes.count(),
        state=pagerState,
        modifier=Modifier.fillMaxSize(1f)
    ) {
            index ->
        val obj = discover.episodes[index]
        Box(
            modifier=Modifier.fillMaxSize(1f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize(1f)
                    .graphicsLayer { alpha = 0.99F }
                    .drawWithContent {
                        if (obj.imageUrl != null) {
                            val colors = listOf(Color.Black, Color.Transparent)
                            drawContent()
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors,
                                    startY = 0f,
                                    endY = 1433f
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        }
                    }
            ) {
                if (obj.imageUrl != null) {
                    WebImage(
                        url=obj.imageUrl,
                        modifier = Modifier.aspectRatio(1f/1f),
                        onVibrantPaletteReceived = {
                                colors ->

                        }
                    )

                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(1f)
                            .background(
                                Color.Black
                            )
                    ) {

                    }
                }
            }
            Row(
                modifier=Modifier.fillMaxSize(15f),
            ) {
                Column(
                    modifier=Modifier.weight(1f).fillMaxWidth(0.5f).fillMaxSize(1f).padding(vertical =150.dp, horizontal=30.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Box(
                        modifier=Modifier.padding(1.dp).background(Color.White)
                    ) {
                        Text("@${obj.season!!.show.name!!}", color = Color(0f, 0f,0f))

                    }
                    Box {

                        Text(obj.name!!, color = Color(1f, 1f, 1f))
                        Text("${obj.published!!.month}-${obj.published!!.day}", color = Color(1f, 1f, 1f, 0.5f))

                    }
                }
                Column(
                    modifier=Modifier.weight(0.4f).padding(vertical=100.dp, horizontal=13.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Spacer(modifier=Modifier.weight(1f))
                    Box(
                        modifier=Modifier.padding(10.dp)
                    ) {
                        WebImage(
                            url = obj.season!!.show.imageUrl!!,
                            modifier = Modifier.clip(RoundedCornerShape(110.dp))
                                .aspectRatio(1f / 1f).width(10.dp).clickable {
                                    navigateStadiusUri(
                                        navController = navController,
                                        uri = obj.season!!.show.uri!!,
                                        context = context
                                    )
                                }
                        )
                    }
                    IconButton(
                        onClick = {
                            onTogglePlayPause()
                        },
                        modifier=Modifier.fillMaxWidth(1f)
                    ) {
                        if (playbackState == PlaybackState.STATE_PLAYING) {
                            Icon(
                                painter= painterResource(R.drawable.ic_pause),
                                "pause",
                                modifier=Modifier.size(258.dp)
                            )
                        } else {
                            Icon(
                                painter= painterResource(R.drawable.ic_play),
                                "play",
                                modifier=Modifier.size(258.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                        },
                        modifier=Modifier.fillMaxWidth(1f)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_heart),
                            "like",
                            modifier = Modifier.size(258.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                        },
                        modifier=Modifier.fillMaxWidth(1f)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_share),
                            "share",
                            modifier = Modifier.size(258.dp)
                        )
                    }
                    Box(
                        modifier=Modifier.padding(10.dp)
                    ) {
                        WebImage(
                            url = obj.season!!.show.imageUrl!!,
                            modifier = Modifier.clip(RoundedCornerShape(110.dp))
                                .aspectRatio(1f / 1f).width(10.dp).clickable {
                                    navigateStadiusUri(
                                        navController = navController,
                                        uri = obj.season!!.show.uri!!,
                                        context = context
                                    )
                                }
                        )
                    }
                }
            }
        }
    }
}
