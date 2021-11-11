package se.stadius.app.ui.screen

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import okhttp3.Dispatcher
import se.stadius.app.models.CanvasObject
import se.stadius.app.service.BrowseService
import se.stadius.app.ui.views.BrowseView

@ExperimentalAnimationApi
@Composable
fun BrowseScreen(navController: NavController, model: BrowseViewModel = viewModel()) {
    val status by model.status.observeAsState()
    val canvasObject by model.canvasObject.observeAsState()
    if (status == 200) {
        if (canvasObject != null) {
            BrowseView(navController, canvasObject!!)
        } else {
            Text("Error")
        }
    } else {
        CircularProgressIndicator()
    }
}

class BrowseViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var status : MutableLiveData<Int> = MutableLiveData(100)
    var canvasObject : MutableLiveData<CanvasObject?> = MutableLiveData(null)
    var url by mutableStateOf("")
    @DelicateCoroutinesApi
    fun load(uriString : String = "stadius:internal:start") {
        if (uriString == url) {
            return
        }
        url = uriString
        viewModelScope.launch(dispatcher) {

            val obj = BrowseService().getBrowse("https://spacious.neocities.org/stadius/browse.json")
            GlobalScope.launch(Dispatchers.Main) {
                 canvasObject.value = obj
                 status.value = 100
                 if (canvasObject.value != null) {
                    status.value = 200
                } else {
                    status.value = 500
                }
            }
        }
    }
}
