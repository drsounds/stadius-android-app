package se.stadius.app.features.category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import se.stadius.app.models.Category
import se.stadius.app.ui.component.GenericView
import se.stadius.app.ui.views.CanvasObjectView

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
        imageUrl = category.imageUrl,
        headerImageUrl = category.headerImageUrl,
        colorScheme = null,
        onBackClicked = {
            navController.popBackStack()
        },
        onShareClicked = {
            onShareClicked()
        }
    ) {
        Row(horizontalArrangement = Arrangement.Start, modifier= Modifier.padding(13.dp)) {
            Text(
                category.name,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color= Color(1f, 1f, 1f, .8f),
                modifier = Modifier.padding(vertical=20.dp)
            )
        }
        if (category.description != null) {
            Text(category.description!!, color = Color(1f, 1f, 1f, 0.5f))
        }
        var i : Long = 0
        for (subObj in category.categories) {
            CanvasObjectView(
                navController = navController,
                canvasObject = subObj,
                fillSize = 0.5f,
                color= contentColorFor(MaterialTheme.colors.surface),
                delay = 10 * i
            )
            i += 1
        }
    }
}