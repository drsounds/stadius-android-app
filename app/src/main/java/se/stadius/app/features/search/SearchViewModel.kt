package se.stadius.app.features.search

import android.content.Context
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
import se.stadius.app.models.Node
import se.stadius.app.models.Results
import se.stadius.app.service.StadiusClient
import se.stadius.app.service.StadiusService

class SearchViewModel : ViewModel() {
    var q : MutableLiveData<String> = MutableLiveData("")
    var status : MutableLiveData<Int> = MutableLiveData(0)
    var nodes : MutableLiveData<MutableList<Node>> = MutableLiveData(mutableListOf())
    var types : MutableLiveData<MutableList<String>> = MutableLiveData(mutableListOf())
    var type : MutableLiveData<String?> = MutableLiveData(null)

    @DelicateCoroutinesApi
    fun loadSearch(q : String, typ: String? = null, context: Context) {
        this.type.value = typ
        this.q.value = q
        StadiusClient(context).search(q, typ, object : Callback<Results<Node>> {
            override fun onResponse(call: Call<Results<Node>>, response: Response<Results<Node>>) {

                GlobalScope.launch(Dispatchers.Main) {
                    if (response.body() != null) {
                        nodes.value = response.body()!!.data
                        types.value = response.body()!!.types
                        status.value = 200
                    } else {
                        status.value = 500
                    }
                }
            }

            override fun onFailure(call: Call<Results<Node>>, t: Throwable) {
                GlobalScope.launch(Dispatchers.Main) {
                    status.value = 500
                }
            }
        })
    }
    fun setType(type: String?) {
        this.type.value = type
    }
}