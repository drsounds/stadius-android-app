package se.stadius.app.ui.views

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import se.stadius.app.ui.screen.StoryletViewModel


@Composable
fun StoryletView(navController: NavController, storyletViewModel: StoryletViewModel) { 
    if (storyletViewModel.storylet != null) {
        val storylet = storyletViewModel.storylet!!

    }
}