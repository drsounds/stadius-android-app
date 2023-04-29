package se.stadius.app.features.player

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlin.text.Regex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.createStadiusService
import se.stadius.app.models.Enclosure

enum class PlaybackState {
    PLAYING,
    PAUSED,
    BUFFERING,
    UNSTARTED
}

class VideoPlayerViewModel : ViewModel() {
    var enclosure: MutableLiveData<Enclosure?> = MutableLiveData(null)
    var position: MutableLiveData<Float> = MutableLiveData(0.0f)
    var duration: MutableLiveData<Float> = MutableLiveData(0.0f)
    var playbackState: MutableLiveData<PlaybackState> = MutableLiveData(PlaybackState.BUFFERING)
    var status: MutableLiveData<Int> = MutableLiveData(100)
    var isLoading: MutableLiveData<Boolean> = MutableLiveData(true)

    @OptIn(DelicateCoroutinesApi::class)
    fun loadEnclosureById(id: String, context: Context) {
        status.value = 100
        val stadiusService = createStadiusService(context)
        viewModelScope.launch {
            val data = stadiusService.getEnclosure(id)
            GlobalScope.launch(Dispatchers.Main) {
                status.value = 200
                enclosure.value = data
            }
        }
    }
    @OptIn(DelicateCoroutinesApi::class)
    fun loadEnclosureByUri(uri: Uri, context: Context) {
        val strUri = uri.toString()
        Log.v("uri", strUri)
        val parts = strUri.split(":")
        if (parts.count() > 2) {
            val contentId = parts[2]

            loadEnclosureById(contentId, context)
        } else {
            throw Error("Invalid content uri")
        }
    }
}