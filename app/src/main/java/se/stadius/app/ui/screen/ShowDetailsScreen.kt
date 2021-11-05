package se.stadius.app.ui.screen

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import se.stadius.app.models.Show
import se.stadius.app.service.RSSFeedService
import se.stadius.app.ui.ShowDetailsView

@Composable
fun ShowDetailsScreen(navController: NavController, showId: String) {
    val showDetailsViewModel = ShowDetailsViewModel()
    val show = showDetailsViewModel.show
    showDetailsViewModel.loadShow(showId, LocalContext.current)
    if (show != null) {
        ShowDetailsView(showDetailsViewModel.show!!)
    }
}

class ShowDetailsViewModel() : ViewModel() {
    var show by mutableStateOf<Show?>()

    suspend fun loadShow(url: String, context : Context) {
        var showService = RSSFeedService()
        show = showService.loadPodcast(url, context)

    }

}