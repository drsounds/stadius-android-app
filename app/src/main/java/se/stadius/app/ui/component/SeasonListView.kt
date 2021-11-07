package se.stadius.app.ui.component

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role.Companion.Button
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import se.stadius.app.models.Season
import java.util.*


@SuppressLint("UnrememberedMutableState")
@Composable
fun SeasonListView(navController: NavController, url: String, seasons : List<Season>) {
    var currentSeasonId by mutableStateOf(seasons[0].id!!)
    Row(horizontalArrangement = Arrangement.Start) {
        Text("Season", modifier=Modifier.padding(13.dp))
        Spacer(modifier = Modifier.weight(1f))
        for (season in seasons) {
            val seasonId = season.id
            val cSeasonId = currentSeasonId
            if ("${season.id}" == "${currentSeasonId}") {
                Button(
                    onClick = {
                        currentSeasonId = season.id
                    },
                    modifier = Modifier
                        .padding(13.dp)
                ) {
                    Text(season.name)
                }
            } else {
                OutlinedButton(
                    onClick = {
                        currentSeasonId = season.id
                    },
                    modifier = Modifier
                        .padding(13.dp)
                ) {
                    Text(season.name)
                }
            }
        }
    }
    for (season in seasons) {
        if ("${season.id}" == "${currentSeasonId}") {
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
}

