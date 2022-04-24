package se.stadius.app.features.library

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import se.stadius.app.createStadiusService
import se.stadius.app.models.Favorite
import se.stadius.app.models.Results
import se.stadius.app.service.StadiusClient

class LibraryViewModel : ViewModel() {
    var status : MutableLiveData<Int> = MutableLiveData(0)
    var objects : MutableLiveData<List<Favorite>> = MutableLiveData(mutableListOf())
    @DelicateCoroutinesApi
    fun loadLibrary(q: String, context : Context) {
        status.value = 100
        viewModelScope.launch {
            val favoritesResult = createStadiusService(context).getFavoriteEpisodes(q)
            GlobalScope.launch(Dispatchers.Main) {
                objects.value = favoritesResult
                status.value = 200
            }
        }
    }
}