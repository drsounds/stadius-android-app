package se.stadius.app.features.create_hub

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import se.stadius.app.models.Hub
import se.stadius.app.service.StadiusServices

class CreateHubViewModel : ViewModel() {
    var status: MutableLiveData<Int> = MutableLiveData(0)
    var hub: MutableLiveData<Hub?> = MutableLiveData(null)

    fun createHub(name: String, description: String, context: Context) {
        status.value = 100
        viewModelScope.launch {
            val result = StadiusServices.hub(context).createHub(name, description)
            withContext(Dispatchers.Main) {
                if (result != null) {
                    hub.value = result
                    status.value = 200
                } else {
                    status.value = 500
                }
            }
        }
    }
}
