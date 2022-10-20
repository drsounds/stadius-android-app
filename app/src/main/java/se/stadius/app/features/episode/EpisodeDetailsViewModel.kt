package se.stadius.app.features.episode

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.preference.PreferenceManager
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

class EpisodeDetailsViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var show: MutableLiveData<Show?> = MutableLiveData(null)
    var position: MutableLiveData<Long> = MutableLiveData(0)
    var episode: MutableLiveData<Episode?> = MutableLiveData(null)
    var isLoading: MutableLiveData<Boolean> = MutableLiveData(true)
    var isSaved : MutableLiveData<Boolean> = MutableLiveData(false)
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
                isSaved.value = !isSaved.value!!
                if (isSaved.value!!) {
                    Toast.makeText(context, "You like that", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Sorry you no longer like this", Toast.LENGTH_LONG)
                        .show()

                }
            }
        }
    }

    fun colorize(c: Color) {
        color.value = c
        AppState.backgroundColor.value = c.copy(alpha = 0.5f)
    }

    @DelicateCoroutinesApi
    fun loadPodcastEpisodeByFeedUrl(showUrl: String, id: String, context: Context) {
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
                            if (_episode.slug == id) {
                                episode.value = _episode
                                season.value = _season
                                selectedSeasonId.value = season.value!!.slug

                                status.value = 200
                                val sharedPref = PreferenceManager.getDefaultSharedPreferences(context)
                                position.value = sharedPref.getLong(episode.value!!.uri + ":position", 0)
                            }
                        }
                    }
                }
            }
        }
    }

    @OptIn(DelicateCoroutinesApi::class)
    fun loadSeasonById(id: String, context: Context) {
        season.value = null
        viewModelScope.launch(dispatcher) {
            val stadiusService = createStadiusService(context)
            viewModelScope.launch {
                val seasonResult = stadiusService.getSeasonById(id)
                GlobalScope.launch(Dispatchers.Main) {
                    if (seasonResult != null) {
                        season.value = seasonResult
                        selectedSeasonId.value = seasonResult.slug
                        status.value = 200
                    }
                }
            }
        }
    }

    @DelicateCoroutinesApi
    fun loadEpisodeById(id: String, refresh : Boolean = false, context: Context) {
        Log.v("id", id)
        if (this.showUrl == showUrl && this.episodeId == id) return;
        this.showUrl = showUrl
        this.episodeId = id
        viewModelScope.launch(dispatcher) {
            GlobalScope.launch(Dispatchers.Main) {
                status.value = 100
                isLoading.value = false
            }
            val stadiusService = createStadiusService(context)
            viewModelScope.launch {
                val episodeResult = stadiusService.getEpisode(id, false)
                if (episodeResult != null) {
                    GlobalScope.launch(Dispatchers.Main) {
                        episode.value = episodeResult
                        isSaved.value = episode.value!!.isSaved
                        show.value = episode.value!!.season!!.show
                        if (show.value == null) {
                            throw Exception("Show is invalid")
                        }
                        val sharedPref = PreferenceManager.getDefaultSharedPreferences(context)
                        position.value = sharedPref.getLong(episode.value!!.uri + ":position", 0)
                        season.value = episode.value!!.season
                        loadSeasonById(season.value!!.slug!!, context)
                        status.value = 200
                    }
                } else {
                    status.value = 500
                    Toast.makeText(context, "Couldn't load episode", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}