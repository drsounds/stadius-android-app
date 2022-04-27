package se.stadius.app.features.episode

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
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
import se.stadius.app.models.*
import se.stadius.app.repositories.ShowRepository
import se.stadius.app.service.StadiusClient

class PlaylistViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var playlist : MutableLiveData<Playlist> = MutableLiveData(null)
    var status : MutableLiveData<Int> = MutableLiveData(0)
    @DelicateCoroutinesApi
    fun savePlaylist(context : Context) {
        viewModelScope.launch {
            createStadiusService(context).toggleCreateFavorite(playlist.value!!.uri)
            GlobalScope.launch(Dispatchers.Main) {

            }
        }
    }

    @DelicateCoroutinesApi
    fun loadElaylistById(id: String, refresh : Boolean = false, context: Context) {
        status.value = 100
        viewModelScope.launch(dispatcher) {
            GlobalScope.launch(Dispatchers.Main) {
            }
            val stadiusService = createStadiusService(context)
            viewModelScope.launch {
                val episodeResult = stadiusService.getPlaylist(id, false)
                if (episodeResult != null) {
                    GlobalScope.launch(Dispatchers.Main) {
                        episode.value = episodeResult
                        isSaved.value = episode.value!!.isSaved
                        show.value = episode.value!!.season!!.show
                        val sharedPref = PreferenceManager.getDefaultSharedPreferences(context)
                        position.value = sharedPref.getLong(episode.value!!.uri + ":position", 0)
                        season.value = episode.value!!.season
                        loadSeasonById(season.value!!.id, context)
                    }
                }
            }
        }
    }
}