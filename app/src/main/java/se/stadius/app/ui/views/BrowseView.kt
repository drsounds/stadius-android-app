package se.stadius.app.ui.views

import android.content.Context
import androidx.compose.material.CircularProgressIndicator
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
import se.stadius.app.models.Storylet
import se.stadius.app.service.BrowseService
import se.stadius.app.service.StoryletService

@Composable
fun BrowseView(navController: NavController, browseViewModel : BrowseViewModel) {
    if (browseViewModel.canvasObject != null) {
        CanvasView(navController = navController, canvasObject = browseViewModel.canvasObject!!)
    } else {
        CircularProgressIndicator()
    }
}

class BrowseViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var status by mutableStateOf<Int>(100)
    var canvasObject by mutableStateOf<CanvasObject?>(null)
    init {
        viewModelScope.launch(dispatcher) {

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