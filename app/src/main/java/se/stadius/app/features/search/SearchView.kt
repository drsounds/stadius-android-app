package se.stadius.app.features.search

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import se.stadius.app.R
import se.stadius.app.models.Category
import se.stadius.app.models.Node
import se.stadius.app.models.SearchResult
import se.stadius.app.ui.component.*
import se.stadius.app.utils.navigateStadiusUri
import java.util.*
import androidx.compose.foundation.lazy.items


@ExperimentalCoilApi
@Composable
fun SearchView(
    navController: NavController,
    q: String,
    status : Int,
    result: SearchResult?,
    nodes: List<Node> = listOf(),
    types: List<String> = listOf(),
    categories: List<Category>?,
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
        Spacer(modifier = Modifier.size(50.dp))

        TextField(
            value = q,
            onValueChange = { value ->
                onValueChange(value)
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = {
                if (q.startsWith("stadius:") || q.startsWith("rss:")) {
                    navigateStadiusUri(
                        navController,
                        q,
                        context
                    )
                }
            })
        )
        if (q.length > 1) {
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
                                            label = nodeType,
                                            onClick = {
                                                selectedNodeType = "all"
                                            }
                                        )
                                    } else {
                                        SecondaryButton(
                                            label = nodeType,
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
                                    Text(
                                        "No results for"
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
                                    ItemRow(
                                        navController = navController,
                                        name = node.name,
                                        description = node.description,
                                        uri = node.uri!!,
                                        imageUrl = node.imageUrl,
                                        position = 0,
                                        duration = 0,
                                        type = node.type,
                                        url = "",
                                        creators = node.creators,
                                        collection = node.collection,
                                        playlist = null,
                                        published = null,
                                        id = node.slug,
                                        showUrl = "",
                                        isExpanded = true,
                                        enclosure = null
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(100.dp))
                        } else {
                            Text("Error")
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
                    Text(
                        "No results for"
                    )
                }
            }
        } else {
            if (categories != null) {
                LazyColumn {

                    items(categories) { node ->
                        NodeRow(
                            navController = navController,
                            node = node
                        )
                    }
                }
            }
        }
    }
}