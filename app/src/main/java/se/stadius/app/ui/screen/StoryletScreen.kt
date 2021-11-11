package se.stadius.app.ui.screen
 

import android.content.Context
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.accompanist.pager.ExperimentalPagerApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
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
fun StoryletScreen(navController: NavController, model : StoryletViewModel = viewModel()) {
    val status by model.status.observeAsState()
    val storylet by model.storylet.observeAsState()
    if (status == 200) {
        if (storylet != null) {
            StoryletView(navController, storylet!!)
        } else {
            Box(modifier= Modifier.fillMaxSize(1f)) {
                Text("An error occurred when loading the storylet", modifier = Modifier.align(Alignment.Center))
            }
        }
    } else if (status == 100) {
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
    var status : MutableLiveData<Int> = MutableLiveData(100)
    var storylet : MutableLiveData<Storylet> = MutableLiveData(null)
    fun loadStorylet(url: String) {
        status.value = 100
        viewModelScope.launch(dispatcher) {
            val story = StoryletService().getStorylet(url)
            GlobalScope.launch(Dispatchers.Main) {
                storylet.value = story
                if (storylet.value != null) {
                    status.value = 200
                } else {
                    status.value = 500
                }

            }
        }
    }
}