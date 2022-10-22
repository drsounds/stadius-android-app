package se.stadius.app.features.search

import android.view.KeyEvent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import kotlinx.coroutines.DelicateCoroutinesApi
import se.stadius.app.utils.navigateStadiusUri
import java.net.URLEncoder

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
