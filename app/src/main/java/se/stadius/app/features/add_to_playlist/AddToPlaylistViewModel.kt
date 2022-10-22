package se.stadius.app.features.add_to_playlist

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.createStadiusService
import se.stadius.app.models.Node
import se.stadius.app.models.Playlist

class AddToPlaylistViewModel : ViewModel() {
    var playlists : MutableLiveData<List<Playlist>> = MutableLiveData(null)
    var nodeToAdd: MutableLiveData<Node> = MutableLiveData(null)
    var status: MutableLiveData<Int> = MutableLiveData(0)

    fun loadPlaylists(context: Context) {
        status.value = 100
        viewModelScope.launch {
            val playlistsResult = createStadiusService(context).getOwnPlaylists()
            GlobalScope.launch {
                if (playlistsResult != null) {
                    playlists.value = playlistsResult
                    status.value = 200
                } else {
                    status.value = 500
                }
            }
        }
    }


    fun addNodeToPlaylist(uri: String, playlistId: String, context: Context) {
        viewModelScope.launch {
            val playlistEntryResult = createStadiusService(context).addNodeToPlaylist(uri, playlistId, 0)

            GlobalScope.launch {
                if (playlistEntryResult != null) {
                    status.value = 200
                } else {
                    status.value = 500
                }
            }
        }
    }
}