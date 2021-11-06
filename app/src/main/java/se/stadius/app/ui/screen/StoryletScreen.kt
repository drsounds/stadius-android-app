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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import se.stadius.app.models.Storylet
import se.stadius.app.service.RSSFeedService
import se.stadius.app.ui.views.StoryletView

@Composable
fun StoryletScreen(navController: NavController, url: String) {
    val storyletViewModel = StoryletViewModel(url, LocalContext.current)
    StoryletView(navController, storyletViewModel)
}

class StoryletViewModel(url: String, context : Context) : ViewModel() {
    var dispatcher = Dispatchers.IO
    var storylet by mutableStateOf<Storylet?>(null)
    init {
        viewModelScope.launch(dispatcher) {

        }
    }
}