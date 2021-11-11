package se.stadius.app.ui.views

import android.content.Context
import androidx.compose.animation.ExperimentalAnimationApi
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

@ExperimentalAnimationApi
@Composable
fun BrowseView(navController: NavController, canvasObject: CanvasObject) {
    CanvasView(navController = navController, canvasObject = canvasObject)
}
