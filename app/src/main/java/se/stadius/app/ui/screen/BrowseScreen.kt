package se.stadius.app.ui.screen

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import se.stadius.app.ui.views.BrowseView
import se.stadius.app.ui.views.BrowseViewModel

@Composable
fun BrowseScreen(navController: NavController) {
    var browseViewModel : BrowseViewModel = BrowseViewModel()
    BrowseView(navController, browseViewModel)
}

