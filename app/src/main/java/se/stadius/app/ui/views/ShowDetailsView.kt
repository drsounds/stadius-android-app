package se.stadius.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import se.stadius.app.models.Show
import se.stadius.app.ui.component.EpisodeRow
import se.stadius.app.ui.component.GenericHeader
import se.stadius.app.ui.component.GenericView
import se.stadius.app.ui.component.SeasonListView
import se.stadius.app.ui.screen.ShowDetailsViewModel
import se.stadius.app.utils.colorFromHTML

@Composable
fun ShowDetailsView(navController: NavController, showDetailsViewModel: ShowDetailsViewModel) {
    if (showDetailsViewModel.show != null) {
        var color = Color(1f, 1f, 1f, .01f)
        if (showDetailsViewModel.show != null) {
            val show = showDetailsViewModel.show!!
            if (showDetailsViewModel.show!!.color != null) {
                color = colorFromHTML(showDetailsViewModel.show!!.color!!)
            }
            GenericView(color = color, height = 8f, imageUrl = show.imageUrl, colorScheme = null) {
                Column(
                    modifier = Modifier.padding(3.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    val show = showDetailsViewModel.show!!
                    GenericHeader(
                        name = show.name,
                        imageUrl = null
                    )
                    SeasonListView(navController, url = show.url!!, seasons = show.seasons)
                }
            }
        }
    } else {
        Box(modifier=Modifier.fillMaxSize(1f)) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}