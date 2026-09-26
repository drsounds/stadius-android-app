package se.stadius.app.features.browse

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import getShimmerColor
import se.stadius.app.R
import se.stadius.app.features.add_playlist_entry.AddPlaylistEntryDialog
import se.stadius.app.ui.component.CardShimmer
import se.stadius.app.ui.component.LabelText

@Composable
fun BrowseScreen(navController: NavController, model: BrowseViewModel = viewModel()) {
    val status by model.status.observeAsState()
    val hub by model.hub.observeAsState()
    val context = LocalContext.current
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.Window)
    var showEditDialog by remember { mutableStateOf(false) }
    var showAddItemDialog by remember { mutableStateOf(false) }
    if (status == 200) {
        if (hub != null) {
            BrowseView(
                navController,
                hub!!,
                editable = model.isEditable,
                onEditClicked = { showEditDialog = true },
                onDeleteClicked = {
                    model.deleteHub(context) { navController.popBackStack() }
                },
                onAddItemClicked = { showAddItemDialog = true },
                onRemoveEntry = { entry -> model.removeEntry(entry.entryId, context) },
                onEditSectionsClicked = { navController.navigate("hub/${hub!!.id}/sections") }
            )

            if (showEditDialog) {
                EditHubDialog(
                    hub = hub!!,
                    onDismissRequest = { showEditDialog = false },
                    onSaveClicked = { name, description ->
                        model.updateHub(name, description, context)
                    }
                )
            }

            if (showAddItemDialog) {
                AddPlaylistEntryDialog(
                    navController = navController,
                    title = stringResource(id = R.string.add_item_to_hub),
                    onDismissRequest = { showAddItemDialog = false },
                    onNodeSelected = { node ->
                        model.addEntry(node, context)
                        showAddItemDialog = false
                    }
                )
            }
        } else {
            LabelText(text = "Error")
        }
    } else {
        Column(modifier= Modifier.shimmer(customShimmer = shimmer).padding(13.dp).fillMaxWidth(1f), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Box(
                modifier = Modifier.height(100.dp)
            )
            Box(
                modifier = Modifier.width(130.dp).height(30.dp).background(getShimmerColor()).shimmer()
            )
            Box(
                modifier = Modifier.width(80.dp).height(20.dp).background(getShimmerColor()).shimmer()
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                CardShimmer(customShimmer = shimmer, modifier = Modifier.width(133.dp))
                CardShimmer(customShimmer = shimmer, modifier = Modifier.width(133.dp))
            }
        }
    }
}

