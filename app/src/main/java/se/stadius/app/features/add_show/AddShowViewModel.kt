package se.stadius.app.features.add_show

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.service.StadiusServices
import se.stadius.app.service.registerShowFeedWithAnyService
import se.stadius.app.models.Show

class AddShowViewModel : ViewModel() {
    var show: MutableLiveData<Show> = MutableLiveData(null)
    var status : MutableLiveData<Int> = MutableLiveData(0)

    fun addShow(url: String, context: Context) {
        status.value = 100
        viewModelScope.launch {
            val result = StadiusServices.registerShowFeedWithAnyService(context, url)
            GlobalScope.launch(Dispatchers.Main) {
                if (result != null) {
                    show.value = result.first
                    status.value = 200
                } else {
                    status.value = 500
                }
            }
        }
    }
}