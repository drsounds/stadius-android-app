package se.stadius.app.features.enclosure

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.google.accompanist.pager.ExperimentalPagerApi
import se.stadius.app.models.Enclosure
import se.stadius.app.ui.component.LabelText

@ExperimentalPagerApi
@Composable
fun EnclosureView(navController: NavController, enclosure : Enclosure) {

    if (enclosure.contentType == "application/json") {
        //  StoryletScreen(navController, enclosure.url!!)
        LabelText(text = "Storylet integration")
    }
}
