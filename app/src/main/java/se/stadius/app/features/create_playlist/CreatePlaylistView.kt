package se.stadius.app.features.create_playlist

import GenericDialog
import androidx.compose.foundation.layout.Column
import androidx.compose.material.Button
import androidx.compose.material.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import se.stadius.app.models.Node
import se.stadius.app.ui.component.PrimaryButton

@Composable
fun CreatePlaylistView(
    navController: NavController,
    onCreatePlaylistClicked: (Node?, String, String) -> Unit,
    onDismissRequest: (Boolean) -> Unit,
    node: Node?
) {
    var name by remember {
        mutableStateOf("")
    }
    var description by remember {
        mutableStateOf("")
    }
    GenericDialog(
        onDismissRequest = {
            onDismissRequest(false)
        }
    ) {
        Column {
            TextField(value = name, onValueChange = { value -> name = value })
            TextField(value = description, onValueChange = { value -> description = value })
            PrimaryButton(
                label = "Create Playlist",
                onClick = {
                    onCreatePlaylistClicked(node, name, description)
                    onDismissRequest(true)
                }
            )
        }
    }
}