package se.stadius.app.features.episode

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import se.stadius.app.service.RSSFeedService

class EpisodeDetailsViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var show : MutableLiveData<Show?> = MutableLiveData(null)
    var episode : MutableLiveData<Episode?> = MutableLiveData(null)
    var season : MutableLiveData<Season?> = MutableLiveData(null)
    var showUrl by mutableStateOf("")
    var status : MutableLiveData<Int> = MutableLiveData(100)
    var episodeId by mutableStateOf<String>("")
    var color : MutableLiveData<Color> = MutableLiveData<Color>(Color.Transparent)
    var selectedSeasonId : MutableLiveData<String?> = MutableLiveData("")
    fun loadEpisode(showUrl: String, id: String, context: Context) {
        if (this.showUrl == showUrl && this.episodeId == id) return;
        this.showUrl = showUrl
        this.episodeId = id
        viewModelScope.launch(dispatcher) {
            var showService = RSSFeedService()

            show.value = showService.loadPodcast(showUrl, context)
            if (show.value != null) {
                for (_season in show.value!!.seasons) {
                    for (_episode in _season.episodes) {
                        if (_episode.id == id) {
                            episode.value = _episode
                            season.value = _season
                            GlobalScope.launch(Dispatchers.Main) {
                                selectedSeasonId.value = season.value!!.id
                            }
                            status.value = 200
                        }
                    }
                }
            }
        }
    }
}