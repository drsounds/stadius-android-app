package se.stadius.app.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import se.stadius.app.models.Node
import se.stadius.app.utils.navigateStadiusUri

@Composable
fun GenericBlurb(
    navController: NavController,
    node: Node
) {
    val context = LocalContext.current
    Box(
        modifier = Modifier.clickable {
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
                .alpha(0.2f)
        )
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(0.5f),
            modifier = Modifier.fillMaxSize()
        ) {

        }
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize(1f).padding(top = 50.dp)
        ) {
            LabelText(
                text = node.name
            )
        }
    }
}