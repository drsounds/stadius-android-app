package se.stadius.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import se.stadius.app.R
import se.stadius.app.models.Show
import se.stadius.app.ui.component.EpisodeRow
import se.stadius.app.ui.component.GenericHeader
import se.stadius.app.ui.component.GenericView
import se.stadius.app.ui.component.SeasonListView
import se.stadius.app.ui.screen.ShowDetailsViewModel
import se.stadius.app.utils.colorFromHTML

@Composable
fun ShowDetailsView(navController: NavController, show: Show?) {
    if (show != null) {
        var color = Color.Transparent
        if (show != null) {
            val show = show!!
            if (show!!.color != null) {
                color = colorFromHTML(show!!.color!!)
            }
            GenericView(color = color, height = 8f, imageUrl = show.imageUrl, colorScheme = null) {
                Column(
                    modifier = Modifier.padding(3.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    GenericHeader(
                        name = show.name,
                        imageUrl = null
                    )
                    Text(
                        stringResource(R.string.description),
                        modifier = Modifier.padding(13.dp),
                        color=Color(1f, 1f, 1f, 0.5f)
                    )
                    SeasonListView(navController, url = show.url!!, seasons = show.seasons)
                }
            }
        }
    }
}