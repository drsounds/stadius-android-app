package se.stadius.app.features.enclosure

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import se.stadius.app.models.Enclosure


class EnclosureViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var enclosure : MutableLiveData<Enclosure?> = MutableLiveData(null)
    var status : MutableLiveData<Int> = MutableLiveData(0)
    fun loadUrl(url: String) {
        viewModelScope.launch(dispatcher) {
            status.value = 100
        }
    }
}