package se.stadius.app.features.create_playlist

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
import se.stadius.app.models.PlaylistEntry

class CreatePlaylistViewModel : ViewModel() {
    var nodeToAdd: MutableLiveData<Node> = MutableLiveData(null)
    var status: MutableLiveData<Int> = MutableLiveData(0)
    var playlist : MutableLiveData<Playlist> = MutableLiveData(null)
    var playlistEntry: MutableLiveData<PlaylistEntry> = MutableLiveData(null)

    fun createPlaylist(node: Node?, name: String, description: String, context: Context) {
        status.value = 100
        val service = createStadiusService(context)
        viewModelScope.launch {
            val playlistResult = service.createPlaylist(name, description)
            if (playlistResult != null) {
                playlist.value = playlistResult
                if (node != null) {
                    val playlistEntryResult = service.addNodeToPlaylist(
                        node.uri!!,
                        playlistResult.slug!!,
                        0
                    )
                    GlobalScope.launch(Dispatchers.Main) {
                        if (playlistEntryResult != null) {
                            playlistEntry.value = playlistEntryResult
                            status.value = 200
                        }
                    }
                } else {
                    status.value = 200
                }
            } else {
                status.value = 500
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