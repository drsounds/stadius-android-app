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
import se.stadius.app.AppState
import se.stadius.app.db
import se.stadius.app.models.Episode
import se.stadius.app.models.SavedObject
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import se.stadius.app.repositories.ShowRepository

class EpisodeDetailsViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var show : MutableLiveData<Show?> = MutableLiveData(null)
    var episode : MutableLiveData<Episode?> = MutableLiveData(null)
    var season : MutableLiveData<Season?> = MutableLiveData(null)
    var showUrl by mutableStateOf("")
    var status : MutableLiveData<Int> = MutableLiveData(100)
    var episodeId by mutableStateOf<String>("")
    var color : MutableLiveData<Color> = MutableLiveData<Color>(Color.Gray)
    var selectedSeasonId : MutableLiveData<String?> = MutableLiveData("")
    var savedObject : MutableLiveData<SavedObject?> = MutableLiveData(null)
    var duration : MutableLiveData<Long> = MutableLiveData(0)
    var position : MutableLiveData<Long> = MutableLiveData(0)

    fun colorize(c: Color) {
        color.value = c
        AppState.backgroundColor.value = c.copy(alpha = 0.5f)

    }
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
                                var favoriteObject = db!!.favoriteDao().getSavedObjectByUri(episode.value!!.uri!!)
                                if (favoriteObject == null) {
                                    favoriteObject = episode.value!!.toSavedObject()
                                    db!!.favoriteDao().insertAll(favoriteObject)
                                }
                                episode.value!!.position = favoriteObject.position
                                episode.value!!.duration = favoriteObject.duration
                                duration.value = favoriteObject.duration
                                position.value = favoriteObject.position
                                this@EpisodeDetailsViewModel.savedObject.value = favoriteObject

                                status.value = 200
                            }
                        }
                    }
                }
            }
        }
    }
}