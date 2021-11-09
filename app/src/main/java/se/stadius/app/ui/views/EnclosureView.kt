package se.stadius.app.ui.views

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import com.google.accompanist.pager.ExperimentalPagerApi
import se.stadius.app.models.Enclosure
import se.stadius.app.ui.screen.EnclosureViewModel
import se.stadius.app.ui.screen.StoryletScreen

@ExperimentalPagerApi
@Composable
fun EnclosureView(navController: NavController, enclosure : Enclosure) {

    if (enclosure.contentType == "application/json") {
        //  StoryletScreen(navController, enclosure.url!!)
        Text("Storylet integration")
    }
}
