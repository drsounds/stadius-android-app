package se.stadius.app.features.home

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import se.stadius.app.models.Hub
import se.stadius.app.models.Playlist
import se.stadius.app.service.StadiusServices

class HomeViewModel : ViewModel() {
    var status: MutableLiveData<Int> = MutableLiveData(0)
    var playlists: MutableLiveData<List<Playlist>> = MutableLiveData(emptyList())
    var hubs: MutableLiveData<List<Hub>> = MutableLiveData(emptyList())

    fun load(context: Context) {
        status.value = 100
        viewModelScope.launch {
            val playlistResult = StadiusServices.playlist(context).getOwnPlaylists()
            val hubResult = StadiusServices.hub(context).getOwnHubs()
            withContext(Dispatchers.Main) {
                playlists.value = playlistResult ?: emptyList()
                hubs.value = hubResult ?: emptyList()
                status.value = 200
            }
        }
    }
}
