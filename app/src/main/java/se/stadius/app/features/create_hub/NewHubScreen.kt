package se.stadius.app.features.create_hub

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

/**
 * The destination the "New hub" entry point opens: creates a hub, then takes
 * you straight to it - mirrors
 * [se.stadius.app.features.create_playlist.NewPlaylistScreen]'s create flow.
 */
@Composable
fun NewHubScreen(
    navController: NavController,
    model: CreateHubViewModel = viewModel()
) {
    val context = LocalContext.current
    val status by model.status.observeAsState(0)
    val hub by model.hub.observeAsState()

    LaunchedEffect(status) {
        if (status == 200 && hub != null) {
            navController.navigate("hub/${hub!!.slug}") {
                popUpTo("create_hub") { inclusive = true }
            }
        }
    }

    CreateHubView(
        onCreateHubClicked = { name, description ->
            model.createHub(name, description, context)
        },
        onDismissRequest = {
            navController.popBackStack()
        }
    )
}
