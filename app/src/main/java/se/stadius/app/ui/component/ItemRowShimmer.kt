package se.stadius.app.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.valentinilk.shimmer.Shimmer
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import getShimmerColor

@Composable
fun ItemRowShimmer(customShimmer: Shimmer) {
    Row(modifier = Modifier.fillMaxWidth(1f).padding(13.dp).shimmer(customShimmer = customShimmer), horizontalArrangement = Arrangement.spacedBy(13.dp)) {
        Box(
            modifier = Modifier.background(getShimmerColor()).width(50.dp).aspectRatio(1f/1f).shimmer()
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Box(modifier = Modifier.background(getShimmerColor()).width(300.dp).height(30.dp).shimmer())
            Box(modifier = Modifier.background(getShimmerColor()).width(100.dp).height(20.dp).shimmer())
        }
    }
}