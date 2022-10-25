package se.stadius.app.features.category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.MaterialTheme
import androidx.compose.material.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import se.stadius.app.models.Category
import se.stadius.app.ui.component.GenericBlurb
import se.stadius.app.ui.component.GenericCard
import se.stadius.app.ui.component.GenericView
import se.stadius.app.ui.component.LabelText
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
            LabelText(
                text = category.name,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(1f, 1f, 1f, .8f),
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
                color= contentColorFor(MaterialTheme.colors.surface),
                delay = 10 * i
            )
            i += 1
        }

        for (show in category.shows) {
            LazyVerticalGrid(
                modifier = Modifier.padding(13.dp),
                columns = GridCells.Adaptive(minSize = 128.dp),
            ) {
                items(category.shows) { node ->
                    GenericBlurb(
                        navController = navController,
                        node = node
                    )
                }
            }
            i += 1
        }
    }
}