package se.stadius.app.features.node

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import se.stadius.app.R
import se.stadius.app.features.add_to_playlist.AddToPlaylistScreen
import se.stadius.app.models.Node
import se.stadius.app.ui.component.ButtonRow

@Composable
fun NodeContextDialog(
    navController: NavController,
    node: Node,
    onDismissRequest: () -> Unit
) {
    var addingToPlaylist by remember {
        mutableStateOf(false)
    }
    Dialog(
        onDismissRequest = onDismissRequest
    ) {
        Column(
            modifier = Modifier.background(Color.DarkGray)
        ) {
            if (node.description != null) {
                Text(
                    node.description!!,
                    modifier= Modifier.padding(13.dp)
                )
            }
            ButtonRow(onClick = { addingToPlaylist = true }, label = stringResource(id = R.string.add_to_playlist) )
            ButtonRow(
                onClick = {
                    if ( node.slug != null) {
                        Log.v("Item navigate", "${node.type}/${node.slug}")
                        navController.navigate(
                            "${node.type}/${node.slug}"
                        )
                    }
                },
                label = stringResource(id = R.string.go_to_item),
            )
            if (addingToPlaylist) {
                AddToPlaylistScreen(
                    navController = navController,
                    onDismissRequest = {
                        playlist, playlistEntry ->
                        addingToPlaylist = false
                    }, node = node
                )
            }
        }
    }
}