package se.stadius.app.features.category

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.accompanist.flowlayout.FlowRow
import getForegroundColor
import se.stadius.app.models.Category
import se.stadius.app.ui.component.GenericBlurb
import se.stadius.app.ui.component.GenericView
import se.stadius.app.ui.component.LabelText
import se.stadius.app.ui.component.canvas.CanvasObjectView

@Composable
fun CategoryDetailsView(
    navController: NavController,
    category: Category,
    onShareClicked: () -> Unit,
    onFavoriteClicked: () -> Unit,
    onFollowClicked: () -> Unit
) {
    GenericView(
        color = category.color,
        imageUrl = null,
        headerImageUrl = category.imageUrl,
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
                text = category.name,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = getForegroundColor(),
                modifier = Modifier.padding(vertical=20.dp)
            )
        }
        LabelText(text = category.description)
        var i : Long = 0
        for (subObj in category.categories) {
            CanvasObjectView(
                navController = navController,
                canvasObject = subObj,
                fillSize = 0.5f,
                color= getForegroundColor(),
                delay = 10 * i
            )
            i += 1
        }

        FlowRow(
            modifier = Modifier.padding(13.dp),
        ) {
            for (node in category.shows) {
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