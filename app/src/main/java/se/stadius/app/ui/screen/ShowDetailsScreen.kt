package se.stadius.app.ui.screen

import android.content.Context
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import se.stadius.app.models.Show
import se.stadius.app.service.RSSFeedService
import se.stadius.app.ui.ShowDetailsView

@Composable
fun ShowDetailsScreen(navController: NavController, url: String) {
    val showDetailsViewModel = ShowDetailsViewModel(url, LocalContext.current)
    ShowDetailsView(navController, showDetailsViewModel)
}

class ShowDetailsViewModel(url: String, context : Context) : ViewModel() {
    val dispatcher = Dispatchers.IO
    var show by mutableStateOf<Show?>(null)
    init {
         viewModelScope.launch(dispatcher) {
             var showService = RSSFeedService()
             show = showService.loadPodcast(url, context)

         }
    }
}