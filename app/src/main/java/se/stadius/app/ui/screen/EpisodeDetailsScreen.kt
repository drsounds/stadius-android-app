package se.stadius.app.ui.screen

import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    episodeDetailsViewModel : EpisodeDetailsViewModel
) {
    if (episodeDetailsViewModel.status == 200) {
        if (episodeDetailsViewModel.episode != null && episodeDetailsViewModel.show != null) {
            EpisodeDetailsView(
                navController,
                episodeDetailsViewModel.episode!!,
                episodeDetailsViewModel.show!!
            )
        } else {
            Box(modifier= Modifier.fillMaxSize(1f)) {
                Text("Error")
            }
        }
    } else {
        Box(modifier= Modifier.fillMaxSize(1f)) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}

class EpisodeDetailsViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var show by mutableStateOf<Show?>(null)
    var episode by mutableStateOf<Episode?>(null)
    var season by mutableStateOf<Season?>(null)
    var showUrl by mutableStateOf("")
    var status by mutableStateOf(100)
    var episodeId by mutableStateOf("")
    fun loadEpisode(showUrl: String, episodeId: String, context: Context) {
        if (this.showUrl == showUrl && this.episodeId == episodeId) return;
        this.showUrl = showUrl
        this.episodeId = episodeId
        viewModelScope.launch(dispatcher) {
            status = 100
            var showService = RSSFeedService()

            show = showService.loadPodcast(showUrl, context)
            if (show != null) {
                for (_season in show!!.seasons) {
                    for (_episode in _season.episodes) {
                        if (_episode.id == episodeId) {
                            episode = _episode
                            season = _season
                            status = 200
                        }
                    }
                }
            }
        }
    }
}