package se.stadius.app.features.storylet

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.models.PlayerItem
import se.stadius.app.models.Storylet
import se.stadius.app.playerViewModel
import se.stadius.app.service.StoryletService
import java.util.*


class StoryletViewModel() : ViewModel() {
    var dispatcher = Dispatchers.IO
    var status : MutableLiveData<Int> = MutableLiveData(100)
    var storylet : MutableLiveData<Storylet> = MutableLiveData(null)
    var duration : MutableLiveData<Int> = MutableLiveData(0)
    var position : MutableLiveData<Int> = MutableLiveData(0)
    var playerItem : MutableLiveData<PlayerItem> = MutableLiveData(null)
    var playbackState : MutableLiveData<Int> = MutableLiveData(0)
    var isMiniPlayerHidden : MutableLiveData<Boolean> = MutableLiveData(false)
    var color : MutableLiveData<Color> = MutableLiveData(Color.Gray)
    fun reportPosition(pos: Int) {
        position.value = pos
    }
    fun showMiniPlayer() {
        this.isMiniPlayerHidden.value = false
    }
    fun hideMiniPlayer() {
        this.isMiniPlayerHidden.value = true
    }
    fun closePlayer() {
        this.storylet.value = null
    }
    @OptIn(DelicateCoroutinesApi::class)
    fun loadStorylet(url: String, pos: Int = 0, context: Context) {
        status.value = 100
        playerViewModel.closePlayer(context)
        viewModelScope.launch(dispatcher) {
            val story = StoryletService().getStorylet(url)
            GlobalScope.launch(Dispatchers.Main) {
                storylet.value = story
                playerItem.value = PlayerItem()
                playerItem.value!!.name = storylet.value!!.name
                playerItem.value!!.authorName = ""
                playerItem.value!!.uri = "stadius:storylet:" + Base64.getEncoder().encodeToString(url.toByteArray())
                playerItem.value!!.contextName = ""
                playerItem.value!!.contextUri = ""
                playerItem.value!!.imageUrl = ""
                playerItem.value!!.authorUri = ""
                playerItem.value!!.mediaContentType = "application/json"
                playerItem.value!!.mediaUrl = url
                duration.value = storylet.value!!.segments.count()
                position.value = pos
                if (storylet.value != null) {
                    status.value = 200
                } else {
                    status.value = 500
                }

            }
        }
    }
}