package se.stadius.app.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import se.stadius.app.R
import se.stadius.app.models.Node
import se.stadius.app.utils.navigateStadiusUri

@Composable
fun GenericBlurb(
    modifier: Modifier = Modifier,
    navController: NavController,
    iconPainter: Painter = painterResource(id = R.drawable.tv),
    node: Node
) {
    val context = LocalContext.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable {
            navigateStadiusUri(
                navController,
                node.uri,
                context
            )
        }
    ) {
        WebImage(
            url = node.imageUrl,
            iconPainter = iconPainter,
            modifier = Modifier
                .aspectRatio(1f / 1f)
                .fillMaxSize(1f)
        )
        LabelText(
            text = node.name
        )
    }
}