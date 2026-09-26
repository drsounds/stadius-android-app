package se.stadius.app.features.show

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.models.Show
import se.stadius.app.service.StadiusServices
import se.stadius.app.service.registerShowFeedWithAnyService


class PodcastDetailsViewModel : ViewModel() {
    var show : MutableLiveData<Show?> = MutableLiveData(null)
    var url by mutableStateOf("")
    var status : MutableLiveData<Int?> = MutableLiveData(100)
    var color : MutableLiveData<Color> = MutableLiveData(Color.Black)
    var selectedSeasonId : MutableLiveData<String> = MutableLiveData(null)

    @DelicateCoroutinesApi
    fun loadURL(url: String, context: Context) {
        if (this.url == url) return;
        this.url = url
        viewModelScope.launch {
            GlobalScope.launch(Dispatchers.Main) {
                status.value = 100
            }
            val result = StadiusServices.registerShowFeedWithAnyService(context, url)
            GlobalScope.launch(Dispatchers.Main) {
                show.value = result?.first

                if (show.value != null) {
                    selectedSeasonId.value = show.value!!.seasons[0].slug

                    status.value = 200
                } else {
                    status.value = 500
                }
            }
        }
    }
}