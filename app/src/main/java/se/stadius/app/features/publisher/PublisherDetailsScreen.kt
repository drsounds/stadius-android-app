package se.stadius.app.features.publisher

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import se.stadius.app.ui.component.GenericViewShimmer
import se.stadius.app.ui.component.LabelText

@Composable
fun PublisherDetailsScreen(navController: NavController, model: PublisherDetailsViewModel = viewModel()) {
    val status by model.status.observeAsState()
    val publisher by model.publisher.observeAsState()
    val context = LocalContext.current
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.Window)
    if (status == 200) {
        if (publisher != null) {
            PublisherDetailsView(
                navController = navController,
                publisher = publisher!!,
                onShareClicked = {
                    model.startShare(context)
                },
                onFavoriteClicked = {
                    model.toggleFavorite(context)
                },
                onFollowClicked = {
                    
                }
            )
        } else {
            LabelText(text = "Error")
        }
    } else if (status == 500) {
    } else {
        GenericViewShimmer(customsShimmer = shimmer)
    }
}

