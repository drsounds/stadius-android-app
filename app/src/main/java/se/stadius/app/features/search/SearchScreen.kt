package se.stadius.app.features.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import kotlinx.coroutines.DelicateCoroutinesApi

/**
 * The Search tab. While its field is empty it shows the content categories; tapping the field
 * without typing anything shows what the latest search found instead.
 */
@ExperimentalCoilApi
@DelicateCoroutinesApi
@ExperimentalComposeUiApi
@Composable
fun SearchScreen(navController: NavController, searchViewModel: SearchViewModel = viewModel()) {
    val q by searchViewModel.q.observeAsState()
    val status by searchViewModel.status.observeAsState(0)
    val result by searchViewModel.node.observeAsState()
    val type by searchViewModel.nodeType.observeAsState()
    val types by searchViewModel.types.observeAsState()
    val nodes by searchViewModel.nodes.observeAsState(mutableListOf())
    val latestNodes by searchViewModel.latestNodes.observeAsState(listOf())
    val latestQuery by searchViewModel.latestQuery.observeAsState("")
    val categories by searchViewModel.categories.observeAsState()

    val context = LocalContext.current
    LaunchedEffect(Unit) {
        searchViewModel.loadCategories(context)
        searchViewModel.restoreLatest(context)
    }

    SearchView(
        navController,
        q = q!!,
        result = result,
        status = status!!,
        types = types!!,
        nodes = nodes!!,
        latestNodes = latestNodes.orEmpty(),
        latestQuery = latestQuery.orEmpty(),
        categories = categories,
        context = context,
        onTypeChange = {
            searchViewModel.setType(type)

        },
        onValueChange = {
            value ->
            searchViewModel.loadSearch(value, type, context)
        }
    )
}
