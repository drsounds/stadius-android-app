package se.stadius.app.features.library

import android.util.Log
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import kotlinx.coroutines.DelicateCoroutinesApi
import se.stadius.app.service.StadiusServices
import se.stadius.app.ui.component.LabelText
import se.stadius.app.utils.navigateStadiusUri

@ExperimentalCoilApi
@ExperimentalFoundationApi
@DelicateCoroutinesApi
@Composable
fun LibraryScreen(navController: NavController, libraryViewModel: LibraryViewModel = viewModel()) {
    val objects by libraryViewModel.objects.observeAsState()
    val status by libraryViewModel.status.observeAsState(100)
    val playlists by libraryViewModel.playlists.observeAsState()
    val hubs by libraryViewModel.hubs.observeAsState(emptyList())
    val uploads by libraryViewModel.uploads.observeAsState()
    val context = LocalContext.current
    val historyFlow = remember { StadiusServices.library(context).observeWatchHistory() }
    val history by historyFlow.collectAsState(initial = listOf())
    if (objects != null && playlists != null) {
        LibraryView(
            navController = navController,
            favorites = objects!!,
            status = status,
            playlists = playlists!!,
            hubs = hubs,
            uploads = uploads,
            history = history,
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
        LabelText(text = "Library")
    }
}