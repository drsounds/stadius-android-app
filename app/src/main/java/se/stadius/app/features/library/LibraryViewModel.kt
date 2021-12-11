package se.stadius.app.features.library

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import se.stadius.app.models.Favorite
import se.stadius.app.models.Results
import se.stadius.app.service.StadiusClient

class LibraryViewModel : ViewModel() {
    var status : MutableLiveData<Int> = MutableLiveData(0)
    var objects : MutableLiveData<List<Favorite>> = MutableLiveData(mutableListOf())
    @DelicateCoroutinesApi
    fun loadLibrary(q: String, context : Context) {
        status.value = 100
        StadiusClient(context).getFavorites(q, object : Callback<Results<Favorite>> {
            override fun onResponse(
                call: Call<Results<Favorite>>,
                response: Response<Results<Favorite>>
            ) {

                GlobalScope.launch(Dispatchers.Main) {
                    objects.value = response.body()!!.objects
                    status.value = 200
                }
            }

            override fun onFailure(call: Call<Results<Favorite>>, t: Throwable) {
                status.value = 500
            }

        })
    }
}