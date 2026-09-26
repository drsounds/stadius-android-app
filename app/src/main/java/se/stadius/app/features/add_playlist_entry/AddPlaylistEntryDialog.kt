package se.stadius.app.features.add_playlist_entry

import GenericDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import se.stadius.app.R
import se.stadius.app.models.Node
import se.stadius.app.ui.component.GenericRow
import se.stadius.app.ui.component.LabelText
import se.stadius.app.ui.component.TextInput

/**
 * The add-item modal shared by the playlist and hub toolbars: search across
 * every registered service, or paste a link (a known provider's own link, or
 * any other http(s) link - resolved via Open Graph, see
 * [se.stadius.app.service.web.WebSkyloftService]). Picking a search result or
 * a resolved link calls [onNodeSelected] and closes.
 */
@Composable
fun AddPlaylistEntryDialog(
    navController: NavController,
    onDismissRequest: () -> Unit,
    onNodeSelected: (Node) -> Unit,
    title: String = stringResource(id = R.string.add_item_to_playlist),
    model: AddPlaylistEntryViewModel = viewModel()
) {
    val context = LocalContext.current
    var tab by remember { mutableStateOf(0) }
    val query by model.query.observeAsState("")
    val results by model.searchResults.observeAsState(emptyList())
    val isSearching by model.isSearching.observeAsState(false)
    val pastedLink by model.pastedLink.observeAsState("")
    val resolvedNode by model.resolvedLinkNode.observeAsState(null)
    val isResolvingLink by model.isResolvingLink.observeAsState(false)
    val linkResolveFailed by model.linkResolveFailed.observeAsState(false)

    GenericDialog(onDismissRequest = onDismissRequest) {
        Column(modifier = Modifier.padding(16.dp)) {
            LabelText(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(stringResource(id = R.string.search)) })
                Tab(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    text = { Text(stringResource(id = R.string.paste_link)) }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (tab == 0) {
                TextInput(
                    value = query,
                    onValueChange = { model.search(it, context) },
                    placeholder = { Text(stringResource(id = R.string.search_placeholder)) }
                )
                if (isSearching) {
                    CircularProgressIndicator(modifier = Modifier.padding(8.dp))
                }
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    items(results) { node ->
                        GenericRow(
                            navController = navController,
                            node = node,
                            onClick = {
                                onNodeSelected(node)
                                true
                            }
                        )
                    }
                }
            } else {
                TextInput(
                    value = pastedLink,
                    onValueChange = { model.resolveLink(it, context) },
                    placeholder = { Text(stringResource(id = R.string.paste_link_placeholder)) }
                )
                if (isResolvingLink) {
                    CircularProgressIndicator(modifier = Modifier.padding(8.dp))
                }
                if (linkResolveFailed) {
                    LabelText(
                        text = stringResource(id = R.string.link_resolve_failed),
                        modifier = Modifier.padding(8.dp)
                    )
                }
                resolvedNode?.let { node ->
                    GenericRow(
                        navController = navController,
                        node = node,
                        onClick = {
                            onNodeSelected(node)
                            true
                        }
                    )
                }
            }
        }
    }
}
