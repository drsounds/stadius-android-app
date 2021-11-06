package se.stadius.app.ui.screen

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import se.stadius.app.service.RSSFeedService
import se.stadius.app.ui.EpisodeDetailsView
import se.stadius.app.ui.ShowDetailsView

@Composable
fun EpisodeDetailsScreen(url: String) {
    val episodeDetailsViewModel = EpisodeDetailsViewModel(url, LocalContext.current)
    EpisodeDetailsView(episodeDetailsViewModel)
}

class EpisodeDetailsViewModel(url: String, context : Context) : ViewModel() {
    var dispatcher = Dispatchers.IO
    var show by mutableStateOf<Show?>(null)
    var episode by mutableStateOf<Episode?>(null)
    var season by mutableStateOf<Season?>(null)
    init {
        viewModelScope.launch(dispatcher) {
            var showService = RSSFeedService()
            show = showService.loadPodcast(url, context)
            if (show != null) {
                val parts = url.split('#')
                if (parts.count() > 0) {
                    val hashvalue = parts[1]
                    val episodeValue = hashvalue.split('=')[1]
                    for (_season in show!!.seasons) {
                        for (_episode in season!!.episodes) {
                            if (_episode.id == episodeValue) {
                                episode = _episode
                                season = _season
                            }
                        }
                    }
                }
            }
        }
    }
}