package se.stadius.app.ui.screen 


import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
fun EnclosureScreen(navController: NavController, url: String) {
    val enclosureViewModel = EnclosureViewModel(url, LocalContext.current)
    EnclosureView(navController, enclosureViewModel)
}

class EnclosureViewModel(url: String, context : Context) : ViewModel() {
    var dispatcher = Dispatchers.IO
    var enclosure by mutableStateOf<Enclosure?>(null)
    init {
        viewModelScope.launch(dispatcher) {

        }
    }
}