package se.stadius.app.features.library

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.GridCells
import androidx.compose.foundation.lazy.LazyVerticalGrid
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.accompanist.flowlayout.FlowMainAxisAlignment
import com.google.accompanist.flowlayout.FlowRow
import se.stadius.app.models.CanvasObject
import se.stadius.app.models.Favorite
import se.stadius.app.ui.component.WebImage
import se.stadius.app.ui.views.BlurbCanvasObjectView
import se.stadius.app.utils.navigateStadiusUri
import java.net.URLEncoder

@ExperimentalFoundationApi
@Composable
fun LibraryView(
    navController : NavController,
    favorites : List<Favorite>,
    onFavoriteClicked: (Favorite) -> Unit,
    onSearch: (String) -> Unit
) {
    var q by remember { mutableStateOf("") }
    val context = LocalContext.current
    Column(modifier= Modifier.fillMaxSize(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.size(50.dp))
        Box(
            modifier = Modifier.padding(13.dp)
        ) {
            TextField(
                value = q,
                onValueChange = { value ->
                    q = value
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = {
                    println("done")
                    if (q.startsWith("stadius:") || q.startsWith("rss:")) {
                        navigateStadiusUri(
                            navController,
                            q,
                            context
                        )
                    } else {
                        navigateStadiusUri(
                            navController,
                            "stadius:search:" + URLEncoder.encode(q, "utf-8"),
                            context
                        )
                    }
                })
            )
        }
    }
    val itemSize: Dp = LocalConfiguration.current.screenWidthDp.dp / 3

    FlowRow(mainAxisSize = com.google.accompanist.flowlayout.SizeMode.Expand, mainAxisAlignment = FlowMainAxisAlignment.SpaceEvenly) {
        favorites.forEachIndexed {
            index, item ->
            BlurbCanvasObjectView(
                navController = navController,
                canvasObject = CanvasObject(
                    name = item.node!!.name,
                    description = item.node!!.description,
                    uri = item.node!!.uri,
                    imageUrl = item.node!!.imageUrl,
                    color = "#000000",
                    colorScheme = null,
                    type = item.type,
                    objects = mutableListOf(),
                    sponsor = null,
                    subType = "",
                    theme = null
                )
            )
        }
    }
}