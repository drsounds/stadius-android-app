package se.stadius.app.ui.screen

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import se.stadius.app.service.RSSFeedService
import se.stadius.app.ui.EpisodeDetailsView

@Composable
fun EpisodeDetailsScreen(
    navController: NavController,
    showUrl: String,
    episodeId: String,
    episodeDetailsViewModel : EpisodeDetailsViewModel = EpisodeDetailsViewModel()
) {
    val context = LocalContext.current
    LaunchedEffect(true) {
        episodeDetailsViewModel.getEpisode(showUrl, episodeId, context)
    }
    EpisodeDetailsView(navController, episodeDetailsViewModel)
}

class EpisodeDetailsViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var show by mutableStateOf<Show?>(null)
    var episode by mutableStateOf<Episode?>(null)
    var season by mutableStateOf<Season?>(null)
    fun getEpisode(url: String, episodeId: String, context : Context) {
        viewModelScope.launch(dispatcher) {
            var showService = RSSFeedService()
            show = showService.loadPodcast(url, context)
            if (show != null) {
                for (_season in show!!.seasons) {
                    for (_episode in _season.episodes) {
                        if (_episode.id == episodeId) {
                            episode = _episode
                            season = _season
                        }
                    }
                }
            }
        }
    }
}