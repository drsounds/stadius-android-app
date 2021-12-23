package se.stadius.app.features.search

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.toUpperCase
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.R
import se.stadius.app.models.Node
import se.stadius.app.models.Results
import se.stadius.app.ui.component.ItemRow
import se.stadius.app.utils.navigateStadiusUri
import java.util.*

@ExperimentalCoilApi
@Composable
fun SearchView(
    navController: NavController,
    q: String,
    status : Int,
    nodes: MutableList<Node> = mutableListOf(),
    types: MutableList<String> = mutableListOf(),
    type: String? = null,
    context: Context,
    onTypeChange: (String?) -> Unit,
    onValueChange: (String) -> Unit
) {
    val selectedType by remember {
        mutableStateOf(null)
    }
    val verticalScrollState = rememberScrollState()
    var expanded by remember { mutableStateOf(false) }
    var selectedIndex by remember { mutableStateOf(types.indexOf(type)) }
    Column(
        modifier = Modifier.fillMaxSize(1f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.size(50.dp))
        Box(
            modifier = Modifier.padding(13.dp)
        ) {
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
        }
        when (status) {
            200 -> {
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.filter),
                        modifier = Modifier.padding(13.dp),
                        fontSize = 19.sp,
                        color = Color(1f, 1f, 1f, 0.5f)
                    )
                    Spacer(modifier = Modifier.weight(1.0f))
                    Box(
                        modifier = Modifier.padding(13.dp)
                    ) {

                        Button(
                            onClick = {
                                expanded = true
                            }
                        ) {
                            var type = ""
                            if (selectedIndex < types.count() && selectedIndex > -1) {
                                type = types[selectedIndex]
                            }
                            Text(type, fontWeight = FontWeight.Bold)


                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                for (type in types) {
                                    DropdownMenuItem(onClick = {
                                        selectedIndex = types.indexOf(type)
                                        onTypeChange(type)
                                        expanded = false
                                    }) {
                                        Text(type.uppercase(Locale.getDefault()))
                                    }
                                }
                            }
                        }
                    }
                }
                if (q.isEmpty()) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "Enter a query to start"
                        )
                    }
                }

                if (!q.isEmpty() && nodes.count() < 1) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "No results for"
                        )
                    }
                }
                Column(
                    modifier=Modifier.verticalScroll(verticalScrollState).fillMaxHeight(1f)
                ) {
                    for (node in nodes) {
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
                            id = node.id!!,
                            showUrl = ""
                        )
                    }
                }
            }
            100 -> {
                Box(modifier = Modifier.fillMaxSize(1f)) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
            }
            else -> {
                Box(modifier = Modifier.fillMaxSize(1f)) {
                    Text("Error")
                }
            }
        }
    }
}