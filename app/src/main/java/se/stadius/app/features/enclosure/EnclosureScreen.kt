package se.stadius.app.features.enclosure


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.google.accompanist.pager.ExperimentalPagerApi
import se.stadius.app.ui.component.LabelText

@ExperimentalPagerApi
@Composable
fun EnclosureScreen(navController: NavController, model: EnclosureViewModel) {
    val status by model.status.observeAsState()
    val enclosure by model.enclosure.observeAsState()
    if (status == 200) {
        if (enclosure != null) {
            EnclosureView(navController, enclosure!!)
        } else {
            LabelText(text = "Loading")
        }
    } else {
        Box(modifier= Modifier.fillMaxSize(1f)) {
            LabelText(text = "Error", modifier = Modifier.align(Alignment.Center))
        }
    }

}