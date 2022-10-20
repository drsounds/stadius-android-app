package se.stadius.app.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.valentinilk.shimmer.Shimmer
import com.valentinilk.shimmer.shimmer

@Composable
fun GenericViewShimmer(customsShimmer: Shimmer) {
    Column(
        modifier = Modifier.shimmer(customShimmer = customsShimmer)
    ) {
        Box(
            modifier= Modifier.background(Color.Gray).fillMaxWidth(1f).height(300.dp).shimmer()
        )
        Box(
            modifier= Modifier.padding(100.dp).fillMaxWidth(1f)
        ) {
            Box(
                modifier = Modifier.background(Color.Gray).fillMaxWidth(1f).height(300.dp).shimmer()
            ) {

            }
        }

    }
}