package se.stadius.app.features.browse

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.service.StadiusServices
import se.stadius.app.models.CanvasObject
import se.stadius.app.models.Hub
import se.stadius.app.service.BrowseService

class BrowseViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var status : MutableLiveData<Int> = MutableLiveData(100)
    var hub : MutableLiveData<Hub?> = MutableLiveData(null)
    var url by mutableStateOf("")
    var q by mutableStateOf("")
    @DelicateCoroutinesApi
    fun load(context: Context, uriString : String = "stadius:view:start", q : String = "") {

        if (uriString == url && q == this.q) {
            return
        }
        status.value = 100;

        url = uriString
        this.q = q
        val path = uriString.replaceFirst("stadius:view:", "").replace(":", "/")
        viewModelScope.launch(dispatcher) {
            val obj = StadiusServices.browse(context).getHub(path)
            GlobalScope.launch(Dispatchers.Main) {
                hub.value = obj
                status.value = 100
                if (hub.value != null) {
                    status.value = 200
                } else {
                    status.value = 500
                }
            }
        }
    }
}