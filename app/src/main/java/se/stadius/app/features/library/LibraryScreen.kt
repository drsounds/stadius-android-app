package se.stadius.app.features.library

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

@Composable
fun LibraryScreen(navController: NavController, libraryViewModel: LibraryViewModel = viewModel()) {
    Box(modifier= Modifier.fillMaxSize(1f)) {
        Text("Hey! Not implemented yet, sorry, haha", modifier = Modifier.align(Alignment.Center))
    }
}