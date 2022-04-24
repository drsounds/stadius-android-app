package se.stadius.app.features.library

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.GridCells
import androidx.compose.foundation.lazy.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.CircularProgressIndicator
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
import coil.annotation.ExperimentalCoilApi
import com.google.accompanist.flowlayout.FlowMainAxisAlignment
import com.google.accompanist.flowlayout.FlowRow
import se.stadius.app.models.CanvasObject
import se.stadius.app.models.Favorite
import se.stadius.app.ui.component.ItemRow
import se.stadius.app.ui.component.WebImage
import se.stadius.app.ui.views.BlurbCanvasObjectView
import se.stadius.app.utils.navigateStadiusUri
import java.net.URLEncoder

@ExperimentalCoilApi
@ExperimentalFoundationApi
@Composable
fun LibraryView(
    navController : NavController,
    favorites : List<Favorite>,
    onFavoriteClicked: (Favorite) -> Unit,
    onSearch: (String) -> Unit,
    status: Int = 100
) {
    var q by remember { mutableStateOf("") }
    val verticalScrollState = rememberScrollState()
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
                    onSearch(value)
                },
                singleLine = true,
            )
        }
        val itemSize: Dp = LocalConfiguration.current.screenWidthDp.dp / 3
        if (status == 100) {
            Box(modifier= Modifier.fillMaxSize(1f)) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }
        Column(
            modifier = Modifier.verticalScroll(verticalScrollState).fillMaxHeight(1f)
        ) {
            for (item in favorites) {

                ItemRow(
                    navController = navController,
                    name = item.node!!.name,
                    description = item.node!!.description,
                    uri = item.node!!.uri!!,
                    imageUrl = item.node!!.imageUrl,
                    position = 0,
                    duration = 0,
                    url = "",
                    type = item.node!!.type,
                    collection = null,
                    creators = mutableListOf(),
                    playlist = null,

                    published = null,
                    id = item.node!!.id!!,
                    showUrl = ""
                )
            }
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}