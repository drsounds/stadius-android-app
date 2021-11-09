package se.stadius.app.ui.screen 


import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.google.accompanist.pager.ExperimentalPagerApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import se.stadius.app.models.Enclosure
import se.stadius.app.service.RSSFeedService
import se.stadius.app.ui.views.EnclosureView

@ExperimentalPagerApi
@Composable
fun EnclosureScreen(navController: NavController, enclosureViewModel: EnclosureViewModel) {
    if (enclosureViewModel.status == 200) {
        if (enclosureViewModel.enclosure != null) {
            EnclosureView(navController, enclosureViewModel.enclosure!!)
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
    var enclosure by mutableStateOf<Enclosure?>(null)
    var status by mutableStateOf(100)
    fun loadUrl(url: String) {
        viewModelScope.launch(dispatcher) {
            status = 100
        }
    }
}