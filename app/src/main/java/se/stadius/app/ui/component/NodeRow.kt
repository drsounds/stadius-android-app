package se.stadius.app.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import se.stadius.app.models.Node

@Composable
fun NodeRow(
    modifier : Modifier = Modifier,
    navController: NavController,
    node: Node,
    isExpanded: Boolean = false,
    onClick: () -> Unit
) {
    ItemRow(
        navController = navController,
        enclosure = null,
        collection = null,
        creators = node.creators,
        description = node.description,
        duration = 0,
        id = node.id,
        imageUrl = node.imageUrl,
        isExpanded = isExpanded,
        name = node.name,
        modifier = modifier,
        playlist = null,
        position = 0,
        published = node.published,
        showUrl = null,
        type = node.type,
        uri = node.uri!!,
        url = node.url,
        onClick = onClick
    )
}