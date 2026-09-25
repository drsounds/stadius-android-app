package se.stadius.app.features.library

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.service.StadiusServices
import se.stadius.app.models.Favorite
import se.stadius.app.models.Playlist

class LibraryViewModel : ViewModel() {
    var status : MutableLiveData<Int> = MutableLiveData(0)
    var objects : MutableLiveData<List<Favorite>> = MutableLiveData(mutableListOf())
    var playlists : MutableLiveData<List<Playlist>> = MutableLiveData(mutableListOf())
    @DelicateCoroutinesApi
    fun loadLibrary(q: String, context : Context) {
        status.value = 100
        viewModelScope.launch {
            val favoritesResult = StadiusServices.library(context).getFavoriteEpisodes(q)
            val playlistsResult = StadiusServices.playlist(context).getOwnPlaylists()
            GlobalScope.launch(Dispatchers.Main) {
                objects.value = favoritesResult
                playlists.value = playlistsResult
                status.value = 200
            }
        }
    }
}