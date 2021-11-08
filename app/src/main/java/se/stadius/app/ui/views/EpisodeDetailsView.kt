package se.stadius.app.ui

import androidx.compose.foundation.background
import java.util.Base64
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Divider
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import se.stadius.app.models.Show
import se.stadius.app.ui.component.*
import se.stadius.app.ui.screen.EpisodeDetailsViewModel
import se.stadius.app.ui.screen.ShowDetailsViewModel
import se.stadius.app.utils.colorFromHTML
import java.util.Base64.getEncoder

@Composable
fun EpisodeDetailsView(navController: NavController, episodeDetailsViewModel: EpisodeDetailsViewModel) {
    if (episodeDetailsViewModel.episode != null) {
        val episode = episodeDetailsViewModel.episode!!
        var color = Color.Gray
        if (episode!!.color!! != null) {
            color = colorFromHTML(episode!!.color!!)
        }
        GenericView(color = color, height = 8f, imageUrl = null, colorScheme = null) {
            Column(
                modifier = Modifier.padding(3.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                val episode = episodeDetailsViewModel.episode!!
                GenericHeader(
                    name = null,
                    imageUrl = episode.imageUrl
                )
                Column(
                    modifier=Modifier.padding(13.dp)
                ) {
                    Button(
                        onClick = {
                            val enclosureUrl = episode.enclosures[0].url!!
                            if (enclosureUrl.endsWith(".json")) {
                                navController.navigate("storylet/" + Base64.getEncoder().encodeToString(enclosureUrl.toByteArray()))

                            } else {
                                navController.navigate("enclosure/" + Base64.getEncoder().encodeToString(enclosureUrl.toByteArray()))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(1f)
                    ) {
                        Text("Play")
                    }
                }
                if (episode.name != null) {
                    Text(
                        episode.name,
                        modifier = Modifier.padding(13.dp),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                if (episode.description != null) {
                    Text(episode.description!!, modifier = Modifier.padding(13.dp))
                }
                Divider(color = Color(1f, 1f, 1f, 0.2f), thickness = 1.dp)
                Row(modifier=Modifier.padding(13.dp)) {
                    Column {
                        Text(
                            "Published",
                            modifier = Modifier.padding(0.dp),
                            color = Color(1f, 1f, 1f, 0.4f)
                        )
                        DateDisplay(date = episode.published)
                    }
                }

                if (episodeDetailsViewModel.show != null) {
                    SeasonListView(
                        navController,
                        url = episodeDetailsViewModel.show!!.url!!,
                        seasons = episodeDetailsViewModel.show!!.seasons,

                    )
                }
            }
        }
    } else {
        Box(modifier=Modifier.fillMaxSize(1f)) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}