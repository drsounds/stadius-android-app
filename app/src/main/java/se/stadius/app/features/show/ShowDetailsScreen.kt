package se.stadius.app.features.show

import android.annotation.SuppressLint
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.flow.map
import se.stadius.app.GetShowByIdQuery
import se.stadius.app.createStadiusService
import se.stadius.app.ui.ShowDetailsView

@SuppressLint("RememberReturnType")
@DelicateCoroutinesApi
@ExperimentalCoilApi
@ExperimentalAnimationApi
@Composable
fun ShowDetailsScreen(
    navController: NavController,
    id: String
) {
    val context = LocalContext.current
    val show = remember {
        createStadiusService(context).apolloClient.query(GetShowByIdQuery(id)).toFlow()
            .map {
              it.data?.show


            }
    }.collectAsState(initial = null)
    if (show.value != null) {
        ShowDetailsView(
            navController,
            show = show.value!!.fullShowNodeFragment
        )
    } else {
        Box(modifier= Modifier.fillMaxSize(1f)) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}