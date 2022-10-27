package se.stadius.app.features.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import kotlinx.coroutines.DelicateCoroutinesApi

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
    val categories by searchViewModel.categories.observeAsState(mutableListOf())

    val context = LocalContext.current

    SearchView(
        navController,
        q = q!!,
        result = result,
        status = status!!,
        types = types!!,
        nodes = nodes!!,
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
