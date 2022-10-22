package se.stadius.app.features.category

import se.stadius.app.features.browse.BrowseViewModel

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import okhttp3.Dispatcher
import se.stadius.app.models.CanvasObject
import se.stadius.app.service.BrowseService
import se.stadius.app.ui.component.CardShimmer
import se.stadius.app.ui.component.ItemRowShimmer
import se.stadius.app.ui.views.BrowseView

@Composable
fun BrowseScreen(navController: NavController, model: BrowseViewModel = viewModel()) {
    val status by model.status.observeAsState()
    val hub by model.hub.observeAsState()
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.Window)
    if (status == 200) {
        if (hub != null) {
            BrowseView(navController, hub!!)
        } else {
            Text("Error")
        }
    } else {
        Column(modifier= Modifier.shimmer(customShimmer = shimmer).padding(13.dp).fillMaxWidth(1f), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Box(
                modifier = Modifier.height(100.dp)
            )
            Box(
                modifier = Modifier.width(130.dp).height(30.dp).background(Color.Gray).shimmer()
            )
            Box(
                modifier = Modifier.width(80.dp).height(20.dp).background(Color.Gray).shimmer()
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                CardShimmer(customShimmer = shimmer, modifier = Modifier.width(133.dp))
                CardShimmer(customShimmer = shimmer, modifier = Modifier.width(133.dp))
            }
        }
    }
}

