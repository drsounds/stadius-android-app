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
import se.stadius.app.AppState
import se.stadius.app.createStadiusService
import se.stadius.app.models.Favorite
import se.stadius.app.models.Show
import se.stadius.app.models.Result
import se.stadius.app.models.Season
import se.stadius.app.repositories.ShowRepository
import se.stadius.app.service.StadiusClient


class ShowDetailsViewModel : ViewModel() {
    var show : MutableLiveData<Show?> = MutableLiveData(null)
    var isSaved : MutableLiveData<Boolean> = MutableLiveData(false)
    var url by mutableStateOf("")
    var status : MutableLiveData<Int?> = MutableLiveData(100)
    var season: MutableLiveData<Season?> = MutableLiveData(null)
    var color : MutableLiveData<Color> = MutableLiveData(Color.Black)
    var selectedSeasonId : MutableLiveData<String> = MutableLiveData(null)
    var id by mutableStateOf("")

    fun colorize(c: Color) {
        color.value = c
        AppState.backgroundColor.value = c.copy(alpha = 0.5f)
    }

    @DelicateCoroutinesApi
    fun saveShow(context : Context) {
        viewModelScope.launch {
            createStadiusService(context).toggleCreateFavorite(show.value!!.uri!!)
            GlobalScope.launch(Dispatchers.Main) {
                isSaved.value = !isSaved.value!!
                if (isSaved.value!!) {
                    Toast.makeText(context, "You like that", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Sorry you no longer like this", Toast.LENGTH_LONG).show()

                }
            }
        }
    }

    @DelicateCoroutinesApi
    fun toggleFollow(context: Context) {
        viewModelScope.launch {

            val stadiusService = createStadiusService(context)
            if (show.value!!.slug != null) {
                val follower = stadiusService.toggleFollowNode("skyloft:show:${show.value!!.slug}")
                if (follower != null) {
                    GlobalScope.launch(Dispatchers.Main) {

                    }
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
            var showService = ShowRepository()
            val podcast =  showService.loadPodcast(url, context)
            GlobalScope.launch(Dispatchers.Main) {
                show.value = podcast

                if (show.value != null) {
                    isSaved.value = show.value!!.isSaved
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
                        selectedSeasonId.value = seasonResult.slug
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
                        isSaved.value = show.value!!.isSaved
                        status.value = 200

                        if (show.value != null) {
                            selectedSeasonId.value = ""
                            if (show.value!!.seasons.count() > 0) {
                                val seasonSlug = show.value!!.seasons[0].slug
                                if (seasonSlug != null) {
                                    loadSeasonById(seasonSlug, context)
                                }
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