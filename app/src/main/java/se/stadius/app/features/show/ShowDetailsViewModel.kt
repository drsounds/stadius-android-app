package se.stadius.app.features.show

import android.content.Context
import android.widget.Toast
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
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import se.stadius.app.models.Favorite
import se.stadius.app.models.Show
import se.stadius.app.models.Result
import se.stadius.app.repositories.ShowRepository
import se.stadius.app.service.StadiusClient


class ShowDetailsViewModel : ViewModel() {
    var show : MutableLiveData<Show?> = MutableLiveData(null)
    var isSaved : MutableLiveData<Boolean> = MutableLiveData(false)
    var url by mutableStateOf("")
    var status : MutableLiveData<Int?> = MutableLiveData(100)
    var color : MutableLiveData<Color> = MutableLiveData(Color.Black)
    var selectedSeasonId : MutableLiveData<String> = MutableLiveData(null)
    var id by mutableStateOf("")

    @DelicateCoroutinesApi
    fun saveShow(context : Context) {
        StadiusClient(context).toggleCreateFavorite(show.value!!.uri!!, object :  Callback<Result<Favorite>> {
            override fun onResponse(
                call: Call<Result<Favorite>>,
                response: Response<Result<Favorite>>
            ) {
                isSaved.value = !isSaved.value!!
                if (isSaved.value!!) {
                    Toast.makeText(context, "You like that", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Sorry you no longer like this", Toast.LENGTH_LONG).show()

                }
            }

            override fun onFailure(call: Call<Result<Favorite>>, t: Throwable) {
                Toast.makeText(context, "We are extremely sad something wrong happened", Toast.LENGTH_LONG).show()
            }

        })
    }


    @DelicateCoroutinesApi
    fun loadPodcastByFeedUrl(url: String, context: Context) {
        if (this.url == url) return;
        this.url = url
        viewModelScope.launch {
            GlobalScope.launch(Dispatchers.Main) {
                status.value = 100
            }
            var showService = ShowRepository()
            val podcast =  showService.loadPodcast(url, context)
            GlobalScope.launch(Dispatchers.Main) {
                show.value = podcast

                if (show.value != null) {
                    isSaved.value = show.value!!.isSaved
                    selectedSeasonId.value = show.value!!.seasons[0].id!!

                    status.value = 200
                } else {
                    status.value = 500
                }
            }
        }
    }

    @DelicateCoroutinesApi
    fun loadShowById(id: String, refresh : Boolean, context: Context) {
        if (this.id == id) return;
        this.id = id
        viewModelScope.launch {
            GlobalScope.launch(Dispatchers.Main) {
                status.value = 100
            }
            val stadiusService = StadiusClient(context)
            stadiusService.getShow(id, refresh, object : Callback<Result<Show>> {
                override fun onResponse(
                    call: Call<Result<Show>>,
                    response: Response<Result<Show>>
                ) {
                    GlobalScope.launch(Dispatchers.Main) {
                        if (response.body()!!.data == null) {
                            status.value = 500
                        }
                        show.value = response.body()!!.data!!
                        isSaved.value = show.value!!.isSaved

                        if (show.value != null) {
                            selectedSeasonId.value = show.value!!.seasons[0].id!!

                            status.value = 200
                        } else {
                            status.value = 500
                        }
                    }
                }

                override fun onFailure(call: Call<Result<Show>>, t: Throwable) {
                    t.printStackTrace()
                }

            })
        }
    }
}