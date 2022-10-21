package se.stadius.app.features.episode

import android.content.Context
import android.content.Intent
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
            createStadiusService(context).toggleCreateFavorite(playlist.value!!.uri!!)
            GlobalScope.launch(Dispatchers.Main) {

            }
        }
    }

    fun startShare(context: Context) {
        val share = Intent(Intent.ACTION_SEND)
        share.type = "text/plain"
        share.addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT)

        // Add data to the intent, the receiving app will decide
        // what to do with it.

        // Add data to the intent, the receiving app will decide
        // what to do with it.
        share.putExtra(Intent.EXTRA_SUBJECT, playlist.value!!.name)
        share.putExtra(
            Intent.EXTRA_TEXT,
            "https://open.skyloft.nu/playlist/" + playlist.value!!.slug
        )
        context.startActivity(Intent.createChooser(share, "Share link!"));
    }

    @DelicateCoroutinesApi
    fun loadPlaylistById(id: String, context: Context) {
        status.value = 100
        viewModelScope.launch(dispatcher) {
            val stadiusService = createStadiusService(context)
            viewModelScope.launch {
                val playlistResult = stadiusService.getPlaylist(id)
                if (playlistResult != null) {
                    GlobalScope.launch(Dispatchers.Main) {
                        playlist.value = playlistResult
                        status.value = 200
                    }
                } else {
                    status.value = 500
                }
            }
        }
    }
}