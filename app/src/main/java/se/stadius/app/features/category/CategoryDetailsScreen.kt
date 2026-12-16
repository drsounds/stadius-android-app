package se.stadius.app.features.category

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
fun CategoryDetailsScreen(navController: NavController, model: CategoryDetailsViewModel = viewModel()) {
    val status by model.status.observeAsState()
    val category by model.category.observeAsState()
    val context = LocalContext.current
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.Window)
    if (status == 200) {
        if (category != null) {
            CategoryDetailsView(
                navController = navController,
                category = category!!,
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
        LabelText(text = "Could not load category", modifier = Modifier.padding(20.dp))
    } else {
        GenericViewShimmer(customsShimmer = shimmer)
    }
}

