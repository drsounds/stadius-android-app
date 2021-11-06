package se.stadius.app.ui.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import se.stadius.app.models.Season


@Composable
fun SeasonListView(navController: NavController, url: String, seasons : List<Season>) {
    for (season in seasons) {
        Text(season.name, color = Color.Gray, modifier = Modifier.padding(13.dp))
        for (episode in season.episodes) {
            EpisodeRow(
                navController,
                id = episode.id,
                name = episode.name,
                description = episode.description,
                imageUrl = episode.imageUrl,
                published = episode.published,
                url = episode.url,
                showUrl = url
            )
        }
    }
}

