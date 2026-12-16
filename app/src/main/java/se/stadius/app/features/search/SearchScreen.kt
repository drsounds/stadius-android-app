package se.stadius.app.features.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import kotlinx.coroutines.DelicateCoroutinesApi

/**
 * The search view, opened from the search icon at the top left of the app bar (Space Play), or the
 * Search tab ([asTab], Stadius). While its field is empty it shows what the latest search found.
 */
@ExperimentalCoilApi
@DelicateCoroutinesApi
@ExperimentalComposeUiApi
@Composable
fun SearchScreen(navController: NavController, searchViewModel: SearchViewModel = viewModel(), asTab: Boolean = false) {
    val q by searchViewModel.q.observeAsState()
    val status by searchViewModel.status.observeAsState(0)
    val result by searchViewModel.node.observeAsState()
    val type by searchViewModel.nodeType.observeAsState()
    val types by searchViewModel.types.observeAsState()
    val nodes by searchViewModel.nodes.observeAsState(mutableListOf())
    val latestNodes by searchViewModel.latestNodes.observeAsState(listOf())
    val latestQuery by searchViewModel.latestQuery.observeAsState("")

    val context = LocalContext.current
    // A fresh visit starts with an empty field (showing the latest results); coming back from a
    // result keeps what was typed.
    var started by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!started && !asTab) {
            started = true
            searchViewModel.loadSearch("", null, context)
        }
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
        context = context,
        asTab = asTab,
        onTypeChange = {
            searchViewModel.setType(type)

        },
        onValueChange = {
            value ->
            searchViewModel.loadSearch(value, type, context)
        }
    )
}
