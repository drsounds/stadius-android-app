package se.stadius.app.features.browse

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi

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

