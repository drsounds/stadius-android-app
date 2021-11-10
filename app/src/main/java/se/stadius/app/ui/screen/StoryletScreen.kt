package se.stadius.app.ui.screen
 

import android.content.Context
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.google.accompanist.pager.ExperimentalPagerApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import se.stadius.app.models.Storylet
import se.stadius.app.service.RSSFeedService
import se.stadius.app.service.StoryletService
import se.stadius.app.ui.views.StoryletView

@ExperimentalAnimationApi
@ExperimentalPagerApi
@Composable
fun StoryletScreen(navController: NavController, storyletViewModel : StoryletViewModel) {
    if (storyletViewModel.status == 200) {
        if (storyletViewModel.storylet != null) {
            StoryletView(navController, storyletViewModel.storylet!!)
        } else {
            Box(modifier= Modifier.fillMaxSize(1f)) {
                Text("An error occurred when loading the storylet", modifier = Modifier.align(Alignment.Center))
            }
        }
    } else if (storyletViewModel.status == 100) {
        Box(modifier= Modifier.fillMaxSize(1f)) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    } else {
        Box(modifier= Modifier.fillMaxSize(1f)) {
            Text("An error occurred when loading the storylet", modifier = Modifier.align(Alignment.Center))
        }
    }


}

class StoryletViewModel() : ViewModel() {
    var dispatcher = Dispatchers.IO
    var status by mutableStateOf<Int>(100)
    var storylet by mutableStateOf<Storylet?>(null)
    fun loadStorylet(url: String) {
        status = 100
        viewModelScope.launch(dispatcher) {
            storylet = StoryletService().getStorylet(url)
            if (storylet != null) {
                status = 200
            } else {
                status = 500
            }
        }
    }
}