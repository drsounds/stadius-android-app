package se.stadius.app.ui.screen

import android.content.Context
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.models.Show
import se.stadius.app.service.RSSFeedService
import se.stadius.app.showDetailsViewModel
import se.stadius.app.ui.ShowDetailsView

@ExperimentalCoilApi
@ExperimentalAnimationApi
@Composable
fun ShowDetailsScreen(
    navController: NavController,
    model: ShowDetailsViewModel = viewModel()
) {
    val status by model.status.observeAsState()
    val show by model.show.observeAsState()
    val color by model.color.observeAsState()
    val selectedSeasonId by model.selectedSeasonId.observeAsState()
    if (status == 200) {
        if (show != null) {
            ShowDetailsView(
                navController,
                show = show!!,
                color = color!!,
                selectedSeasonId = selectedSeasonId!!,
                onSeasonSelected = {
                    seasonId ->
                    showDetailsViewModel.selectedSeasonId.value = seasonId
                }
            )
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
    var show : MutableLiveData<Show?> = MutableLiveData(null)
    var url by mutableStateOf("")
    var status : MutableLiveData<Int?> = MutableLiveData(100)
    var color : MutableLiveData<Color> = MutableLiveData(Color.Black)
    var selectedSeasonId : MutableLiveData<String> = MutableLiveData(null)

    @DelicateCoroutinesApi
    fun loadURL(url: String, context: Context) {
        if (this.url == url) return;
        this.url = url
        viewModelScope.launch {
            status.value = 100
            var showService = RSSFeedService()
            show.value = showService.loadPodcast(url, context)
            if (show.value != null) {
                GlobalScope.launch(Dispatchers.Main) {
                    selectedSeasonId.value = show.value!!.seasons[0].id!!
                }
                status.value = 200
            } else {
                status.value = 500
            }
        }
    }
}