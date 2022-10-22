package se.stadius.app.features.library

import android.util.Log
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import kotlinx.coroutines.DelicateCoroutinesApi
import se.stadius.app.utils.navigateStadiusUri

@ExperimentalCoilApi
@ExperimentalFoundationApi
@DelicateCoroutinesApi
@Composable
fun LibraryScreen(navController: NavController, libraryViewModel: LibraryViewModel = viewModel()) {
    val objects by libraryViewModel.objects.observeAsState()
    val status by libraryViewModel.status.observeAsState(100)
    val playlists by libraryViewModel.playlists.observeAsState()
    val context = LocalContext.current
    if (objects != null && playlists != null) {
        LibraryView(
            navController = navController,
            favorites = objects!!,
            status = status,
            playlists = playlists!!,
            onFavoriteClicked = { favorite ->
                Log.v("NAVURI", favorite.node!!.uri)
                navigateStadiusUri(
                    navController = navController,
                    uri = "skyloft:${favorite.node!!.type}:${favorite.node!!.slug}",
                    context = context
                )
            },
            onSearch = { q ->
                libraryViewModel.loadLibrary(q, context)
            }
        )
    } else {
        Text("Library")
    }
}