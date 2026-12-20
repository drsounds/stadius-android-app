@file:Suppress("OPT_IN_IS_NOT_ENABLED")

package se.stadius.app.features.search

import android.content.Context
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.activity.compose.BackHandler
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import getForegroundColor
import se.stadius.app.R
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import se.stadius.app.deeplink.DeepLinks
import se.stadius.app.deeplink.ServiceProviders
import se.stadius.app.features.categories.CategoriesGrid
import se.stadius.app.models.Category
import se.stadius.app.models.Node
import se.stadius.app.models.SearchResult
import se.stadius.app.ui.component.*
import se.stadius.app.utils.navigateStadiusUri
import se.stadius.app.utils.stringByResource


@OptIn(ExperimentalMaterial3Api::class)
@ExperimentalCoilApi
@Composable
fun SearchView(
    navController: NavController,
    q: String,
    status : Int,
    result: SearchResult?,
    nodes: List<Node> = listOf(),
    types: List<String> = listOf(),
    latestNodes: List<Node> = listOf(),
    latestQuery: String = "",
    categories: List<Category>? = null,
    type: String? = null,
    context: Context,
    onTypeChange: (String?) -> Unit,
    onValueChange: (String) -> Unit
) {
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.Window)
    val selectedType by remember {
        mutableStateOf(null)
    }
    val verticalScrollState = rememberScrollState()
    var expanded by remember { mutableStateOf(false) }
    var selectedNodeType by remember { mutableStateOf("all") }
    var selectedIndex by remember { mutableStateOf(types.indexOf(type)) }
    val horizontalScrollState = rememberScrollState()
    Column(
        modifier = Modifier.fillMaxSize(1f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // While the field is active (focused, or holding text) a back arrow (and the back button)
        // empties it and leaves it, back to the categories.
        val focusManager = LocalFocusManager.current
        var focused by remember { mutableStateOf(false) }
        val active = focused || q.isNotEmpty()
        val leave = {
            if (q.isNotEmpty()) onValueChange("")
            focusManager.clearFocus()
        }
        BackHandler(enabled = active) { leave() }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (active) {
                IconButton(onClick = leave) {
                    Icon(
                        painter = painterResource(id = R.drawable.arrow_back),
                        contentDescription = stringResource(R.string.search_back),
                        tint = getForegroundColor(),
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(13.dp))
            }
            TextField(
                value = q,
                onValueChange = { value ->
                    onValueChange(value)
                },
                singleLine = true,
                placeholder = { Text(stringResource(R.string.search_placeholder)) },
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 13.dp)
                    .onFocusChanged { focused = it.isFocused },
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = {
                    // Like Spotify: entering a link (spacify:..., an
                    // open.spacify.se URL or e.g. a YouTube URL) opens it.
                    if (q.startsWith("stadius:") || q.startsWith("rss:") || DeepLinks.isDeepLink(q)) {
                        navigateStadiusUri(
                            navController,
                            q,
                            context
                        )
                    }
                })
            )
        }
        val deepLink = DeepLinks.parse(q)
        if (deepLink != null) {
            Row(
                modifier = Modifier.padding(20.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                PrimaryButton(
                    label = "Open ${deepLink.type} on ${ServiceProviders.get(deepLink.provider)?.name ?: deepLink.provider}",
                    onClick = {
                        navigateStadiusUri(
                            navController,
                            q,
                            context
                        )
                    }
                )
            }
        } else if (q.length > 1) {
            if (status != 0) {

                when (status) {
                    200 -> {
                        if (result != null) {

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .padding(13.dp)
                                    .horizontalScroll(horizontalScrollState)

                            ) {
                                for (nodeType in types) {
                                    if (nodeType == selectedNodeType) {
                                        PrimaryButton(
                                            label = stringByResource(nodeType),
                                            onClick = {
                                                selectedNodeType = "all"
                                            }
                                        )
                                    } else {
                                        BorderedButton(
                                            label = stringByResource(nodeType),
                                            onClick = {
                                                selectedNodeType = nodeType
                                            }
                                        )
                                    }
                                }
                                /*DropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false }
                                ) {
                                    for (rowType in types) {
                                        DropdownMenuItem(onClick = {
                                            selectedIndex = types.indexOf(rowType)
                                            onTypeChange(rowType)
                                            expanded = false
                                        }) {
                                            Text(rowType.uppercase(Locale.getDefault()))
                                        }
                                    }
                                }*/
                            }
                            if (q.isNotEmpty() && nodes.count() < 1) {
                                Row(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    LabelText(
                                        text = stringResource(R.string.search_no_results, q)
                                    )
                                }
                            }
                            var subNodes = nodes

                            if (subNodes.count() > 28) {
                               // subNodes = subNodes.subList(0, 28)
                            }
                            var visibleNodes = mutableListOf<Node>()
                            for (subNode in subNodes) {
                                if (subNode.type == selectedNodeType || selectedNodeType == "all") {
                                    visibleNodes.add(subNode)
                                }
                            }
                            LazyColumn {
                                items(visibleNodes) {
                                    node ->
                                    GenericRow(
                                        navController = navController,
                                        node = node,
                                        isExpanded = true,
                                        position = 0,
                                        isVideo = node.isVideo,
                                        onClick = {
                                            false
                                        }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(100.dp))
                        } else {
                            LabelText(text = "Error")
                        }
                    }
                    100 -> {
                        Column {
                            ItemRowShimmer(customShimmer = shimmer)
                            ItemRowShimmer(customShimmer = shimmer)
                            ItemRowShimmer(customShimmer = shimmer)
                            ItemRowShimmer(customShimmer = shimmer)
                            ItemRowShimmer(customShimmer = shimmer)
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.padding(20.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    LabelText(
                        text = stringResource(R.string.search_no_results, q)
                    )
                }
            }
        } else if (latestNodes.isNotEmpty() && (focused || categories?.isEmpty() == true)) {
            // The field tapped but nothing typed yet (or no categories to show): what the latest
            // search found.
            LazyColumn {
                item {
                    LabelText(
                        text = stringResource(R.string.search_latest) + if (latestQuery.isNotBlank()) " · “$latestQuery”" else "",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp)
                    )
                }
                items(latestNodes) { node ->
                    GenericRow(
                        navController = navController,
                        node = node,
                        isExpanded = true,
                        position = 0,
                        isVideo = node.isVideo,
                        onClick = { false }
                    )
                }
                item { Spacer(modifier = Modifier.height(100.dp)) }
            }
        } else if (categories?.isEmpty() != true) {
            // Nothing typed: the categories (while they load, their placeholders).
            CategoriesGrid(navController, categories)
        }
    }
}