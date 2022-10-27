package se.stadius.app.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.valentinilk.shimmer.Shimmer
import com.valentinilk.shimmer.shimmer
import getShimmerColor

@Composable
fun CardShimmer(modifier : Modifier = Modifier, customShimmer: Shimmer) {
    Column(
        modifier = modifier.shimmer(customShimmer = customShimmer),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(1f)
                .aspectRatio(1f / 1f)
                .background(
                    getShimmerColor()
                )
                .shimmer()
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(30.dp)
                    .background(
                        getShimmerColor()
                    )
                    .shimmer()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(10.dp)
                    .background(
                        getShimmerColor()
                    )
                    .shimmer()
            )
        }
    }
}