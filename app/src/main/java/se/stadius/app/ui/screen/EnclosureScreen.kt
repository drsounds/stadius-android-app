package se.stadius.app.ui.screen 


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.google.accompanist.pager.ExperimentalPagerApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import se.stadius.app.models.Enclosure
import se.stadius.app.ui.views.EnclosureView

@ExperimentalPagerApi
@Composable
fun EnclosureScreen(navController: NavController, model: EnclosureViewModel) {
    val status by model.status.observeAsState()
    val enclosure by model.enclosure.observeAsState()
    if (status == 200) {
        if (enclosure != null) {
            EnclosureView(navController, enclosure!!)
        } else {
            Text("Loading")
        }
    } else {
        Box(modifier= Modifier.fillMaxSize(1f)) {
            Text("Error", modifier = Modifier.align(Alignment.Center))
        }
    }

}

class EnclosureViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var enclosure : MutableLiveData<Enclosure?> = MutableLiveData(null)
    var status : MutableLiveData<Int> = MutableLiveData(0)
    fun loadUrl(url: String) {
        viewModelScope.launch(dispatcher) {
            status.value = 100
        }
    }
}