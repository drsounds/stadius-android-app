package se.stadius.app.features.browse

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import okhttp3.Dispatcher
import se.stadius.app.models.CanvasObject
import se.stadius.app.service.BrowseService
import se.stadius.app.ui.views.BrowseView

@OptIn(ExperimentalCoilApi::class)
@ExperimentalAnimationApi
@Composable
fun BrowseScreen(navController: NavController, model: BrowseViewModel = viewModel()) {
    val status by model.status.observeAsState()
    val hub by model.hub.observeAsState()
    if (status == 200) {
        if (hub != null) {
            BrowseView(navController, hub!!)
        } else {
            Text("Error")
        }
    } else {
        Box(modifier= Modifier.fillMaxSize(1f)) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}

