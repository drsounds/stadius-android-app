package se.stadius.app.features.storylet

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.rememberPagerState
import kotlinx.coroutines.runBlocking
import se.stadius.app.models.Storylet


@ExperimentalAnimationApi
@ExperimentalPagerApi
@Composable
fun StoryletView(
    navController: NavController,
    storylet: Storylet,
    currentPage: Int,
    duration: Int = 0,
    onReportPosition : (Int) -> Unit
) {
    val pagerState = rememberPagerState()
    Column {
        HorizontalPager(
            count = storylet.segments.count(),
            state = pagerState,
            modifier = Modifier.fillMaxSize(1f)
        ) { page ->
            StoryletSegmentView(
                navController,
                segment = storylet.segments[page],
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
        Spacer(
            modifier = Modifier.size(28.dp)
        )
    }
}