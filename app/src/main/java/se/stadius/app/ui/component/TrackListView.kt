package se.stadius.app.ui.component

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import se.stadius.app.models.Track

@Composable
fun TrackListView(
    navController: NavController,
    tracks: List<Track>
) {
    for (track in tracks) {
        GenericRow(
            navController = navController,
            node = track,
            onClick = { false }
        )
    }
}