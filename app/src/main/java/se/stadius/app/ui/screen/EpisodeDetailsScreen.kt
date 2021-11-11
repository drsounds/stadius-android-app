package se.stadius.app.ui.screen

import android.content.Context
import android.util.Log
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
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import se.stadius.app.service.RSSFeedService
import se.stadius.app.ui.EpisodeDetailsView

@ExperimentalAnimationApi
@Composable
fun EpisodeDetailsScreen(
    navController: NavController,
    episodeDetailsViewModel : EpisodeDetailsViewModel,
    playerViewModel: PlayerViewModel
) {
    if (episodeDetailsViewModel.status == 200) {
        if (episodeDetailsViewModel.episode != null && episodeDetailsViewModel.show != null) {
            EpisodeDetailsView(
                navController,
                episodeDetailsViewModel.episode!!,
                episodeDetailsViewModel.show!!,
                episodeDetailsViewModel,
                playerViewModel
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
    var color : MutableLiveData<Color> = MutableLiveData<Color>(Color.Gray)
    var currentSeasonId : MutableLiveData<String?> = MutableLiveData(null)
    fun loadEpisode(showUrl: String, id: String, context: Context) {
        if (this.showUrl == showUrl && this.episodeId == id) return;
        this.showUrl = showUrl
        this.episodeId = id
        viewModelScope.launch(dispatcher) {
            var showService = RSSFeedService()

            show = showService.loadPodcast(showUrl, context)
            if (show != null) {
                for (_season in show!!.seasons) {
                    for (_episode in _season.episodes) {
                        if (_episode.id == id) {
                            episode = _episode
                            season = _season
                            GlobalScope.launch(Dispatchers.Main) {
                                currentSeasonId.value = season!!.id
                            }
                            status = 200
                        }
                    }
                }
            }
        }
    }
}