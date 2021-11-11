package se.stadius.app.ui.screen

import android.content.Context
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.models.Show
import se.stadius.app.service.RSSFeedService
import se.stadius.app.ui.ShowDetailsView

@ExperimentalAnimationApi
@Composable
fun ShowDetailsScreen(
    navController: NavController,
    showDetailsViewModel: ShowDetailsViewModel
) {
    if (showDetailsViewModel.status == 200) {
        if (showDetailsViewModel.show != null) {
            ShowDetailsView(navController, showDetailsViewModel)
        } else {
            Box(modifier= Modifier.fillMaxSize(1f)) {
                Text("An error occurred")
            }
        }
    } else {
        Box(modifier= Modifier.fillMaxSize(1f)) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}

class ShowDetailsViewModel : ViewModel() {
    var show by mutableStateOf<Show?>(null)
    var url by mutableStateOf("")
    var status by mutableStateOf(100)
    var color : MutableLiveData<Color> = MutableLiveData(Color.Black)
    var currentSeasonId : MutableLiveData<String> = MutableLiveData(null)
    fun loadURL(url: String, context: Context) {
        if (this.url == url) return;
        this.url = url
        viewModelScope.launch {
            status = 100
            var showService = RSSFeedService()
            show = showService.loadPodcast(url, context)
            if (show != null) {
                GlobalScope.launch(Dispatchers.Main) {
                    currentSeasonId.value = show!!.seasons[0].id!!
                }
                status = 200
            } else {
                status = 500
            }
        }
    }
}