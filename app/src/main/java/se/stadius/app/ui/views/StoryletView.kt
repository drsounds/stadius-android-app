package se.stadius.app.ui.views

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.rememberPagerState
import kotlinx.coroutines.runBlocking
import se.stadius.app.models.Storylet
import se.stadius.app.ui.component.GenericView
import se.stadius.app.ui.screen.StoryletViewModel


@ExperimentalAnimationApi
@ExperimentalPagerApi
@Composable
fun StoryletView(navController: NavController, storylet : Storylet) {
    val pagerState = rememberPagerState()
    HorizontalPager(
        count = storylet.segments.count(),
        state = pagerState,
        modifier = Modifier.fillMaxSize(1f)
    ) { page ->
        StoryletSegmentView(
            navController,
            storyletSegment = storylet.segments[page],
            isCurrent = pagerState.currentPage == page,
            onSegmentFinished = {
                runBlocking {
                    if (pagerState.currentPage + 1 < pagerState.pageCount) {
                        pagerState.scrollToPage(pagerState.currentPage + 1)
                    }
                }
            }
        )
    }
}