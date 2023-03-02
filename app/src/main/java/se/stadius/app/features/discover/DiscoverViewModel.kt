package se.stadius.app.features.discover

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.createStadiusService
import se.stadius.app.models.Discover
import se.stadius.app.models.Episode
import se.stadius.app.service.StadiusService

class DiscoverViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var discover : MutableLiveData<Discover?> = MutableLiveData(null)
    var status : MutableLiveData<Int> = MutableLiveData(100)
    @DelicateCoroutinesApi
    fun load(uriString: String, context : Context) {
        status.value = 100
        viewModelScope.launch(dispatcher) {

            val stadiusService = createStadiusService(context)
            val obj = stadiusService.getDiscover(uriString, context)
            GlobalScope.launch(Dispatchers.Main) {
                discover.value = obj
                if (discover.value != null) {
                    status.value = 200
                } else {
                    status.value = 500
                }
            }
        }
    }
}