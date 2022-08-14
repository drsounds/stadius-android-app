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
import se.stadius.app.createStadiusService
import se.stadius.app.models.*
import se.stadius.app.repositories.ShowRepository
import se.stadius.app.service.StadiusClient


class ShowDetailsViewModel : ViewModel() {
    var show : MutableLiveData<Show?> = MutableLiveData(null)
    var url by mutableStateOf("")
    var status : MutableLiveData<Int?> = MutableLiveData(100)
    var season: MutableLiveData<Season?> = MutableLiveData(null)
    var color : MutableLiveData<Color> = MutableLiveData(Color.Black)
    var selectedSeasonId : MutableLiveData<String> = MutableLiveData(null)
    var id by mutableStateOf("")
    @DelicateCoroutinesApi
    fun toggleFollow(context : Context) {
        viewModelScope.launch {
            var follower : Follower? = null
            if (show.value!!.isSaved) {
                follower = createStadiusService(context).follow(show.value!!.uri!!)
                GlobalScope.launch(Dispatchers.Main) {
                    show.value!!.isFollowing = true
                    Toast.makeText(context, "You are following this show", Toast.LENGTH_LONG).show()
                }
            } else {
                follower = createStadiusService(context).unfollow(show.value!!.uri!!)
                GlobalScope.launch(Dispatchers.Main) {
                    show.value!!.isFollowing = false
                    Toast.makeText(context, "You no longer following this show", Toast.LENGTH_LONG).show()
                }
            }
        }
    }


    @DelicateCoroutinesApi
    fun loadPodcastByFeedUrl(url: String, context: Context) {
        if (this.url == url) return;
        this.url = url
        viewModelScope.launch {
            GlobalScope.launch(Dispatchers.Main) {
                status.value = 100
            }
            val showService = ShowRepository()
            val podcast =  showService.loadPodcast(url, context)
            GlobalScope.launch(Dispatchers.Main) {
                show.value = podcast

                if (show.value != null) {
                    selectedSeasonId.value = ""
                    status.value = 200
                } else {
                    status.value = 500
                }
            }
        }
    }

    @OptIn(DelicateCoroutinesApi::class)
    fun loadSeasonById(id: String, context: Context) {
        season.value = null
        viewModelScope.launch(Dispatchers.Main) {
            val stadiusService = createStadiusService(context)
            viewModelScope.launch {
                val seasonResult = stadiusService.getSeasonById(id)
                GlobalScope.launch(Dispatchers.Main) {
                    if (seasonResult != null) {
                        season.value = seasonResult
                        selectedSeasonId.value = seasonResult.id
                        status.value = 200
                    }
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
            val stadiusService = createStadiusService(context)
            viewModelScope.launch {
                val showResult = stadiusService.getShow(id, refresh)

                GlobalScope.launch(Dispatchers.Main) {
                    if (showResult != null) {
                        show.value = showResult

                        if (show.value != null) {
                            selectedSeasonId.value = ""
                            if (show.value!!.seasons.count() > 0) {
                                loadSeasonById(show.value!!.seasons[0].id, context)
                            }
                        } else {
                            status.value = 500
                        }
                    } else {
                        status.value = 500
                    }
                }
            }
        }
    }
}