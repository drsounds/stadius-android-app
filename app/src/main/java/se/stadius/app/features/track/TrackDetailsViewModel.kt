package se.stadius.app.features.track

import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.preference.PreferenceManager
import kotlinx.coroutines.*
import se.stadius.app.AppState
import se.stadius.app.createStadiusService
import se.stadius.app.models.Track

class TrackDetailsViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var position: MutableLiveData<Long> = MutableLiveData(0)
    var track: MutableLiveData<Track?> = MutableLiveData(null)
    var trackId : MutableLiveData<String> = MutableLiveData(null)
    var isLoading: MutableLiveData<Boolean> = MutableLiveData(true)
    var isFavorite : MutableLiveData<Boolean> = MutableLiveData(false)
    var status: MutableLiveData<Int> = MutableLiveData(100)
    var color: MutableLiveData<Color> = MutableLiveData<Color>(Color.Gray)

    @DelicateCoroutinesApi
    fun toggleFavorite(context : Context) {
        viewModelScope.launch {
            createStadiusService(context).toggleFavoriteNode(track.value!!.uri!!)
            GlobalScope.launch(Dispatchers.Main) {
                isFavorite.value = !isFavorite.value!!
                if (isFavorite.value!!) {
                    Toast.makeText(context, "Thanks for saving!", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Sorry you no longer like this", Toast.LENGTH_LONG)
                        .show()

                }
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
        share.putExtra(Intent.EXTRA_SUBJECT, track.value!!.name)
        share.putExtra(
            Intent.EXTRA_TEXT,
            "https://open.skyloft.nu/track/" + track.value!!.slug
        )
        context.startActivity(Intent.createChooser(share, "Share link!"));
    }

    fun colorize(c: Color) {
        color.value = c
        AppState.backgroundColor.value = c.copy(alpha = 0.5f)
    }

    @DelicateCoroutinesApi
    fun loadTrackById(id: String, refresh : Boolean = false, context: Context) {
        Log.v("id", id)
        if (this.trackId.value == id) return;
        this.trackId.value = id
        viewModelScope.launch(dispatcher) {
            GlobalScope.launch(Dispatchers.Main) {
                status.value = 100
                isLoading.value = false
            }
            val stadiusService = createStadiusService(context)
            viewModelScope.launch {
                val trackResult = stadiusService.getTrack(id, false)
                if (trackResult != null) {
                    GlobalScope.launch(Dispatchers.Main) {
                        track.value = trackResult
                        isFavorite.value = track.value!!.isSaved
                        isFavorite.value = track.value!!.isFavorite
                        if (track.value == null) {
                            throw Exception("Track is invalid")
                        }
                        val sharedPref = PreferenceManager.getDefaultSharedPreferences(context)
                        status.value = 200
                    }
                } else {
                    status.value = 500
                    Toast.makeText(context, "Couldn't load track", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}