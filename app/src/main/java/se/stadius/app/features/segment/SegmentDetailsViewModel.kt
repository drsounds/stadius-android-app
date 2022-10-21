package se.stadius.app.features.segment

import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import se.stadius.app.AppState
import se.stadius.app.createStadiusService
import se.stadius.app.features.node.NodeDetailsViewModel
import se.stadius.app.models.Node
import se.stadius.app.models.Segment

class SegmentDetailsViewModel : NodeDetailsViewModel<Node>() {
    var dispatcher = Dispatchers.IO
    var position: MutableLiveData<Long> = MutableLiveData(0)
    var isLoading: MutableLiveData<Boolean> = MutableLiveData(true)
    var segmentUrl by mutableStateOf("")
    var status: MutableLiveData<Int> = MutableLiveData(100)
    var segmentId by mutableStateOf<String>("")
    var selectedSeasonId: MutableLiveData<String?> = MutableLiveData("")
    var segment: MutableLiveData<Segment>
        get() {
            return node as MutableLiveData<Segment>
        }
        set(value) {
            node = value as MutableLiveData<Node>
        }

    override val type : String
        get() {
            return "segment"
        }
    /*
    @DelicateCoroutinesApi
    fun toggleFavorite(context : Context) {
        viewModelScope.launch {
            createStadiusService(context).toggleCreateFavorite(segment.value!!.uri!!)
            GlobalScope.launch(Dispatchers.Main) {
                isFavorite.value = !isFavorite.value!!
                if (isFavorite.value!!) {
                    Toast.makeText(context, "Thanks for saving!", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Sorry you no longer like this", Toast.LENGTH_LONG)
                        .show()

                }
            }
        }
    }

    */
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
                val segmentResult = stadiusService.getSegment(id)
                if (segmentResult != null) {
                    GlobalScope.launch(Dispatchers.Main) {
                        segment.value = segmentResult
                        status.value = 200
                        //position.value = sharedPref.getLong(segment.value!!.uri + ":position", 0)
                    }
                } else {
                    Toast.makeText(context, "Couldn't load segment", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}