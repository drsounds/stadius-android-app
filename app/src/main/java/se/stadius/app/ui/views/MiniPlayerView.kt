package se.stadius.app.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import se.stadius.app.ui.component.WebImage
import se.stadius.app.ui.screen.PlayerViewModel
import se.stadius.app.utils.colorFromHTML


@Composable
fun MiniPlayerView(navController: NavController, playerViewModel: PlayerViewModel) {
    if (playerViewModel.track != null) {
        val track = playerViewModel.track!!
        if (track!!.episode != null) {
            val episode = track.episode!!
            var color = Color.Gray
            if (episode.color != null) {
                color = colorFromHTML(episode.color!!)
            }
            Row(
                modifier = Modifier.background(color).padding(5.dp).clickable {
                   navController.navigate("player")
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                WebImage(url = episode.imageUrl!!)
                Column(verticalArrangement = Arrangement.Center, modifier=Modifier.padding(5.dp)) {
                    if (episode.name != null) {
                        Text(episode.name)
                    }
                    if (episode.season != null) {
                        val season = episode.season
                        val show = season.show
                        if (show.name != null) {
                            Text(show.name)
                        }

                    }
                }
            }
        }
    }
}