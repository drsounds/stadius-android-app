package se.stadius.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import se.stadius.app.models.Show
import se.stadius.app.ui.component.EpisodeRow
import se.stadius.app.ui.component.GenericHeader
import se.stadius.app.ui.component.GenericView

@Composable
fun ShowDetailsView(show: Show) {
    GenericView(color = Color.Black, height = 8f, image = null) {
        Column(
            modifier = Modifier.padding(3.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            GenericHeader(
                name = show.name
            )
            for (season in show.seasons) {
                Text(season.name, color = Color.Gray)
                for (episode in season.episodes) {
                    EpisodeRow(
                        name = episode.name,
                        description = episode.description,
                        imageUrl = episode.imageUrl,
                        published = episode.published
                    )
                }
            }
        }
    }
}