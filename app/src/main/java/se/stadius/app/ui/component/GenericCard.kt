package se.stadius.app.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import se.stadius.app.models.Node
import se.stadius.app.utils.navigateStadiusUri

@Composable
fun GenericCard(
    modifier: Modifier = Modifier,
    navController: NavController,
    node: Node
) {
    val context = LocalContext.current
    Box(
        modifier = modifier.clip(RoundedCornerShape(13.dp)).shadow(5.dp).background(Color.Black).clickable {
            navigateStadiusUri(
                navController,
                node.uri,
                context
            )
        }
    ) {
        WebImage(
            url = node.imageUrl,
            Modifier
                .aspectRatio(16f / 9f)
                .fillMaxSize(1f)
                .alpha(1f)
        )
        if (node.type == "episode") {
            WatchProgressBar(
                uri = node.uri,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize(1f).padding(top = 50.dp)
        ) {
            LabelText(
                text = node.name,
                color = Color.White
            )
        }
    }
}