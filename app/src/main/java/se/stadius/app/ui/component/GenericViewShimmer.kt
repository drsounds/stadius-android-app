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
fun GenericViewShimmer(customsShimmer: Shimmer) {
    Column(
        modifier = Modifier.shimmer(customShimmer = customsShimmer)
    ) {
        Box(
            modifier=Modifier.height(80.dp)
        )
        Box(
            modifier= Modifier
                .background(getShimmerColor())
                .fillMaxWidth(1f)
                .aspectRatio(16f / 9f)
                .shimmer()
        )
        Box(
            modifier= Modifier
                .padding(10.dp)
                .fillMaxWidth(1f)
        ) {
            Box(
                modifier = Modifier
                    .background(getShimmerColor())
                    .fillMaxWidth(1f)
                    .height(30.dp)
                    .shimmer()
            ) {

            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Box(
            modifier= Modifier.fillMaxWidth(1f)
        ) {
            Box(
                modifier = Modifier
                    .background(getShimmerColor())
                    .fillMaxWidth(0.3f)
                    .height(40.dp)
                    .shimmer()
            ) {

            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier= Modifier.fillMaxWidth(1f)
        ) {
            Box(
                modifier = Modifier
                    .background(getShimmerColor())
                    .fillMaxWidth(0.8f)
                    .height(150.dp)
                    .shimmer()
            ) {

            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier= Modifier.fillMaxWidth(1f)
        ) {
            Box(
                modifier = Modifier
                    .background(getShimmerColor())
                    .fillMaxWidth(0.7f)
                    .height(50.dp)
                    .shimmer()
            ) {

            }
        }

    }
}