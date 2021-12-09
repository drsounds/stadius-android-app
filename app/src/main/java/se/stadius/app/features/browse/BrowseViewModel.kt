package se.stadius.app.features.browse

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
import se.stadius.app.models.CanvasObject
import se.stadius.app.service.BrowseService

class BrowseViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var status : MutableLiveData<Int> = MutableLiveData(100)
    var canvasObject : MutableLiveData<CanvasObject?> = MutableLiveData(null)
    var url by mutableStateOf("")
    var q by mutableStateOf("")
    @DelicateCoroutinesApi
    fun load(uriString : String = "stadius:view:browse", q : String = "") {

        if (uriString == url && q == this.q) {
            return
        }
        status.value = 100;

        url = uriString
        this.q = q
        val path = uriString.replaceFirst("stadius:view:", "").replace(":", "/")
        viewModelScope.launch(dispatcher) {

            val obj = BrowseService().getBrowse("https://api.nplay.se/view/${path}?q=" + q)
            GlobalScope.launch(Dispatchers.Main) {
                canvasObject.value = obj
                status.value = 100
                if (canvasObject.value != null) {
                    status.value = 200
                } else {
                    status.value = 500
                }
            }
        }
    }
}