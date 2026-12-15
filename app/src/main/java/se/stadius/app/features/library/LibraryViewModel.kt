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
import se.stadius.app.models.Hub
import se.stadius.app.models.Playlist
import se.stadius.app.models.Episode
import se.stadius.app.service.SpacifyStadiusService
import se.stadius.app.service.spacify.SpacifyAuth

class LibraryViewModel : ViewModel() {
    var status : MutableLiveData<Int> = MutableLiveData(0)
    var objects : MutableLiveData<List<Favorite>> = MutableLiveData(mutableListOf())
    var playlists : MutableLiveData<List<Playlist>> = MutableLiveData(mutableListOf())
    var hubs : MutableLiveData<List<Hub>> = MutableLiveData(mutableListOf())
    // Space Play: the videos the signed-in user uploaded; null where the app
    // has no uploads (Stadius, or signed out of Spacify), which hides the tab.
    var uploads : MutableLiveData<List<Episode>?> = MutableLiveData(null)
    @DelicateCoroutinesApi
    fun loadLibrary(q: String, context : Context) {
        status.value = 100
        viewModelScope.launch {
            val favoritesResult = StadiusServices.library(context).getFavoriteEpisodes(q)
            val playlistsResult = StadiusServices.playlist(context).getOwnPlaylists()
            val hubsResult = StadiusServices.hub(context).getOwnHubs()
            val spacify = StadiusServices.show(context) as? SpacifyStadiusService
            val uploadsResult = if (spacify != null && SpacifyAuth.isSignedIn(context)) spacify.getUploadedVideos() else null
            GlobalScope.launch(Dispatchers.Main) {
                uploads.value = uploadsResult
                objects.value = favoritesResult
                playlists.value = playlistsResult
                hubs.value = hubsResult ?: emptyList()
                status.value = 200
            }
        }
    }
}