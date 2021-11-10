package se.stadius.app.ui.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.navigation.NavController
import se.stadius.app.ui.component.GenericView
import se.stadius.app.ui.component.WebImage
import se.stadius.app.ui.screen.PlayerViewModel
import se.stadius.app.utils.colorFromHTML

@Composable
fun PlayerView(navController: NavController, playerViewModel: PlayerViewModel) {
    if (playerViewModel.track != null) {
        val track = playerViewModel.track

        if (track!!.episode != null) {
            val episode = track!!.episode
            GenericView(
                color = colorFromHTML(episode!!.color),
                imageUrl = episode!!.imageUrl,
                height = 300f,
                colorScheme = null
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (episode!!.imageUrl != null) {
                        WebImage(
                            episode!!.imageUrl!!
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Button(onClick = {

                        }) {
                            Text("Play")
                        }
                    }
                }
            }
        }
    }
}