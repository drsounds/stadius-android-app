package se.stadius.app.ui.screen

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import se.stadius.app.models.CanvasObject
import se.stadius.app.service.BrowseService
import se.stadius.app.ui.views.BrowseView

@ExperimentalAnimationApi
@Composable
fun BrowseScreen(navController: NavController, browseViewModel: BrowseViewModel) {
    if (browseViewModel.status == 200) {
        if (browseViewModel.canvasObject != null) {
            BrowseView(navController, browseViewModel.canvasObject!!)
        } else {
            Text("Error")
        }
    } else {
        CircularProgressIndicator()
    }
}

class BrowseViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var status by mutableStateOf<Int>(100)
    var canvasObject by mutableStateOf<CanvasObject?>(null)
    var url by mutableStateOf("")
    fun load(uriString : String = "stadius:internal:start") {
        if (uriString == url) {
            return
        }
        url = uriString
        viewModelScope.launch(dispatcher) {

            status = 100

            canvasObject =
                BrowseService().getBrowse("https://spacious.neocities.org/stadius/browse.json")
            if (canvasObject != null) {
                status = 200
            } else {
                status = 500
            }
        }
    }
}
