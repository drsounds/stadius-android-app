package se.stadius.app.features.storylet
 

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
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.accompanist.pager.ExperimentalPagerApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.models.Storylet
import se.stadius.app.service.StoryletService
import se.stadius.app.ui.views.StoryletView

@ExperimentalAnimationApi
@ExperimentalPagerApi
@Composable
fun StoryletScreen(navController: NavController, model : StoryletViewModel = viewModel()) {
    val status by model.status.observeAsState()
    val storylet by model.storylet.observeAsState()
    val position by model.position.observeAsState(0)

    if (status == 200) {
        if (storylet != null) {
            StoryletView(
                navController,
                storylet!!,

                onReportPosition = {
                    position ->
                    model.reportPosition(position)
                },
                currentPage = position!!
            )
        } else {
            Box(modifier= Modifier.fillMaxSize(1f)) {
                Text("An error occurred when loading the storylet", modifier = Modifier.align(Alignment.Center))
            }
        }
    } else if (status == 100) {
        Box(modifier= Modifier.fillMaxSize(1f)) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    } else {
        Box(modifier= Modifier.fillMaxSize(1f)) {
            Text("An error occurred when loading the storylet", modifier = Modifier.align(Alignment.Center))
        }
    }


}