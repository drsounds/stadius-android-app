package se.stadius.app.features.browse

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import se.stadius.app.ui.component.CardShimmer
import se.stadius.app.ui.component.LabelText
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
            LabelText(text = "Error")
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

