package se.stadius.app.features.segment

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.preference.PreferenceManager
import kotlinx.coroutines.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import se.stadius.app.AppState
import se.stadius.app.createStadiusService
import se.stadius.app.models.Segment
import se.stadius.app.models.Result
import se.stadius.app.models.Favorite
import se.stadius.app.repositories.ShowRepository
import se.stadius.app.service.StadiusClient

class SegmentDetailsViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var position: MutableLiveData<Long> = MutableLiveData(0)
    var segment: MutableLiveData<Segment?> = MutableLiveData(null)
    var isLoading: MutableLiveData<Boolean> = MutableLiveData(true)
    var isSaved : MutableLiveData<Boolean> = MutableLiveData(false)
    var segmentUrl by mutableStateOf("")
    var status: MutableLiveData<Int> = MutableLiveData(100)
    var segmentId by mutableStateOf<String>("")
    var color: MutableLiveData<Color> = MutableLiveData<Color>(Color.Gray)
    var selectedSeasonId: MutableLiveData<String?> = MutableLiveData("")

    @DelicateCoroutinesApi
    fun saveSegment(context : Context) {
        viewModelScope.launch {
            createStadiusService(context).toggleCreateFavorite(segment.value!!.uri!!)
            GlobalScope.launch(Dispatchers.Main) {
                isSaved.value = !isSaved.value!!
                if (isSaved.value!!) {
                    Toast.makeText(context, "You like that", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Sorry you no longer like this", Toast.LENGTH_LONG)
                        .show()

                }
            }
        }
    }

    fun colorize(c: Color) {
        color.value = c
        AppState.backgroundColor.value = c.copy(alpha = 0.5f)
    }

    @DelicateCoroutinesApi
    fun loadSegmentById(id: String, refresh : Boolean = false, context: Context) {
        Log.v("id", id)
        if (this.segmentUrl == segmentUrl && this.segmentId == id) return;
        this.segmentUrl = segmentUrl
        this.segmentId = id
        viewModelScope.launch(dispatcher) {
            GlobalScope.launch(Dispatchers.Main) {
                status.value = 100
                isLoading.value = false
            }
            val stadiusService = createStadiusService(context)
            viewModelScope.launch {
                val segmentResult = stadiusService.getSegment(id, false)
                if (segmentResult != null) {
                    GlobalScope.launch(Dispatchers.Main) {
                        segment.value = segmentResult
                        //position.value = sharedPref.getLong(segment.value!!.uri + ":position", 0)
                    }
                } else {
                    Toast.makeText(context, "Couldnt load segment", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}