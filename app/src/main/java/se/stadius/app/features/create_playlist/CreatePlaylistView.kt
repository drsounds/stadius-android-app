package se.stadius.app.features.create_playlist

import GenericDialog
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.navigation.NavController
import se.stadius.app.models.Node
import se.stadius.app.ui.component.PrimaryButton

@OptIn(ExperimentalMaterial3Api::class)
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