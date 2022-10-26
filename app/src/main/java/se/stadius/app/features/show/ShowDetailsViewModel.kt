package se.stadius.app.features.show

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.AppState
import se.stadius.app.models.Show
import se.stadius.app.models.Season
import se.stadius.app.service.StadiusRepository
import javax.inject.Inject


@HiltViewModel
class ShowDetailsViewModel @Inject constructor(
    private val repository: StadiusRepository
) : ViewModel() {
    var show : MutableLiveData<Show?> = MutableLiveData(null)
    var isFollowing : MutableLiveData<Boolean> = MutableLiveData(false)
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
    fun toggleFollow() {
        viewModelScope.launch {
            val follower = repository.toggleFollowNode("skyloft:show:${show.value!!.slug}")
            GlobalScope.launch(Dispatchers.Main) {
                isFollowing.value = follower != null
            }
        }
    }

    fun startShare() {
        /*val share = Intent(Intent.ACTION_SEND)
        share.type = "text/plain"
        share.addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT)

        // Add data to the intent, the receiving app will decide
        // what to do with it.

        // Add data to the intent, the receiving app will decide
        // what to do with it.
        share.putExtra(Intent.EXTRA_SUBJECT, show.value!!.name)
        share.putExtra(
            Intent.EXTRA_TEXT,
            "https://open.skyloft.nu/show/" + show.value!!.slug
        )
        context.startActivity(Intent.createChooser(share, "Share link!"))

         */
    }

    fun loadSeasonById(id: String) {
         season.value = null
        viewModelScope.launch(Dispatchers.Main) {
           viewModelScope.launch {
                val seasonResult = repository.getSeasonById(id)
                GlobalScope.launch(Dispatchers.Main) {
                    if (seasonResult != null) {
                        season.value = seasonResult
                        selectedSeasonId.value = seasonResult.slug
                        if (selectedSeasonId.value == null) {
                            throw NullPointerException("Selected season ID is NULL")
                        }
                        status.value = 200
                    }
                }
            }
        }
    }
    @DelicateCoroutinesApi
    fun loadShowById(id: String, refresh : Boolean) {
        if (this.id == id) return
        this.id = id
        viewModelScope.launch {
            GlobalScope.launch(Dispatchers.Main) {
                status.value = 100
            }
            viewModelScope.launch {
                val showResult = repository.getShow(id, refresh)

                GlobalScope.launch(Dispatchers.Main) {
                    if (showResult != null) {
                        show.value = showResult
                        isFollowing.value = show.value!!.isSaved
                        status.value = 200

                        if (show.value != null) {
                            isFollowing.value = show.value!!.isFollowing
                            selectedSeasonId.value = ""
                            if (show.value!!.seasons.isNotEmpty()) {
                                val seasonSlug = show.value!!.seasons[0].slug
                                selectedSeasonId.value = seasonSlug
                                loadSeasonById(seasonSlug)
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