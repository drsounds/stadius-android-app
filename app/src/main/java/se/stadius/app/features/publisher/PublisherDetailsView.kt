package se.stadius.app.features.publisher

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.accompanist.flowlayout.FlowRow
import se.stadius.app.models.Publisher
import se.stadius.app.ui.component.GenericBlurb
import se.stadius.app.ui.component.GenericView
import se.stadius.app.ui.component.LabelText
import se.stadius.app.ui.views.CanvasObjectView

@Composable
fun PublisherDetailsView(
    navController: NavController,
    publisher: Publisher,
    onShareClicked: () -> Unit,
    onFavoriteClicked: () -> Unit,
    onFollowClicked: () -> Unit
) {
    GenericView(
        color = publisher.color,
        imageUrl = null,
        headerImageUrl = publisher.imageUrl,
        colorScheme = null,
        onBackClicked = {
            navController.popBackStack()
        },
        onShareClicked = {
            onShareClicked()
        }
    ) {
        Row(horizontalArrangement = Arrangement.Start, modifier= Modifier.padding(13.dp)) {
            LabelText(
                text = publisher.name,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(vertical=20.dp)
            )
        }
        LabelText(text = publisher.description)
        var i : Long = 0
        FlowRow(
            modifier = Modifier.padding(13.dp),
        ) {
            for (node in publisher.shows) {
                GenericBlurb(
                    modifier = Modifier.fillMaxWidth(0.5f).padding(10.dp),
                    navController = navController,
                    node = node
                )
            }
            i += 1
        }
    }
}