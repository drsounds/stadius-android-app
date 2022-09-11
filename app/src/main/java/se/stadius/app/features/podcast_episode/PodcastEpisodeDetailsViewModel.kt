package se.stadius.app.features.podcast_episode

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import se.stadius.app.AppState
import se.stadius.app.createStadiusService
import se.stadius.app.models.Episode
import se.stadius.app.models.Result
import se.stadius.app.models.Favorite
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import se.stadius.app.repositories.ShowRepository
import se.stadius.app.service.StadiusClient

class PodcastEpisodeDetailsViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var show: MutableLiveData<Show?> = MutableLiveData(null)
    var episode: MutableLiveData<Episode?> = MutableLiveData(null)
    var season: MutableLiveData<Season?> = MutableLiveData(null)
    var showUrl by mutableStateOf("")
    var status: MutableLiveData<Int> = MutableLiveData(100)
    var episodeId by mutableStateOf<String>("")
    var color: MutableLiveData<Color> = MutableLiveData<Color>(Color.Gray)
    var selectedSeasonId: MutableLiveData<String?> = MutableLiveData("")

    @DelicateCoroutinesApi
    fun saveEpisode(context : Context) {
        viewModelScope.launch {
            createStadiusService(context).toggleCreateFavorite(episode.value!!.uri!!)
            GlobalScope.launch(Dispatchers.Main) {
                episode.value!!.isSaved = !episode.value!!.isSaved
                Toast.makeText(context, "Liked", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun colorize(c: Color) {
        color.value = c
        AppState.backgroundColor.value = c.copy(alpha = 0.5f)

    }
    @OptIn(DelicateCoroutinesApi::class)
    fun loadEpisode(showUrl: String, id: String, context: Context) {
        if (this.showUrl == showUrl && this.episodeId == id) return;
        this.showUrl = showUrl
        this.episodeId = id
        viewModelScope.launch(dispatcher) {
            GlobalScope.launch(Dispatchers.Main) {
                status.value = 100
            }
            var showService = ShowRepository()

            val podcast = showService.loadPodcast(showUrl, context)
            GlobalScope.launch(Dispatchers.Main) {
                show.value = podcast
                if (show.value != null) {
                    for (_season in show.value!!.seasons) {
                        for (_episode in _season.episodes) {
                            if (_episode.id == id) {
                                episode.value = _episode
                                season.value = _season
                                selectedSeasonId.value = season.value!!.id

                                status.value = 200
                            }
                        }
                    }
                }
            }
        }
    }
}