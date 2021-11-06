package se.stadius.app.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.google.accompanist.pager.ExperimentalPagerApi
import se.stadius.app.ui.views.StoryletView

@ExperimentalPagerApi
@Composable
fun StoryletPage(navController: NavController, url: String) {
    val storyletViewModel = StoryletViewModel(url, LocalContext.current)
    StoryletView(navController, storyletViewModel)
}