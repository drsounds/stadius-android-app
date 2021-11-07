package se.stadius.app.ui.views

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
import se.stadius.app.ui.component.GenericView
import se.stadius.app.ui.screen.StoryletViewModel


@ExperimentalPagerApi
@Composable
fun StoryletView(navController: NavController, storyletViewModel: StoryletViewModel) {
    val pagerState = rememberPagerState()
    if (storyletViewModel.status == 200) {
        if (storyletViewModel.storylet != null) {
            val storylet = storyletViewModel.storylet!!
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
        } else {
            Box(modifier=Modifier.fillMaxSize(1f)) {
                Text("An error occurred when loading the storylet", modifier = Modifier.align(Alignment.Center))
            }
        }
    } else if (storyletViewModel.status == 100) {
        Box(modifier=Modifier.fillMaxSize(1f)) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}