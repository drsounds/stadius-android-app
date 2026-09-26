package se.stadius.app.features.browse

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import getForegroundColor
import se.stadius.app.R
import se.stadius.app.models.Hub
import se.stadius.app.models.HubEntry
import se.stadius.app.ui.component.GenericRow
import se.stadius.app.ui.component.LabelText
import se.stadius.app.ui.component.canvas.CanvasObjectView
import se.stadius.app.utils.colorFromHTML

@ExperimentalCoilApi
@ExperimentalAnimationApi
@Composable
fun BrowseView(
    navController: NavController,
    hub: Hub,
    editable: Boolean = false,
    onEditClicked: () -> Unit = {},
    onDeleteClicked: () -> Unit = {},
    onAddItemClicked: () -> Unit = {},
    onRemoveEntry: (HubEntry) -> Unit = {},
    onEditSectionsClicked: () -> Unit = {}
) {
    var scrollState = rememberScrollState(0)
    val colorHex = hub.colorHex
    var colors = arrayOf(colorFromHTML(colorHex), colorFromHTML(colorHex))
    val colorScheme = hub.colorScheme
    if (colorScheme != null) {
        colors = arrayOf(colorScheme.primaryColor, colorScheme.secondaryColor)
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    Column {
        Row(horizontalArrangement = Arrangement.Start, modifier=Modifier.padding(13.dp)) {
            LabelText(
                text = hub.name,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(1f, 1f, 1f, .8f),
                modifier = Modifier.padding(vertical=20.dp)
            )
        }
        LabelText(text = hub.description, color = Color(1f, 1f, 1f, 0.5f))

        if (editable) {
            Row(
                modifier = Modifier.padding(horizontal = 13.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onEditSectionsClicked) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_sections),
                        tint = getForegroundColor(),
                        contentDescription = stringResource(id = R.string.edit_sections)
                    )
                }
                IconButton(onClick = onAddItemClicked) {
                    Icon(
                        painter = painterResource(id = R.drawable.add_circle),
                        tint = getForegroundColor(),
                        contentDescription = stringResource(id = R.string.add_item)
                    )
                }
                IconButton(onClick = onEditClicked) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_edit),
                        tint = getForegroundColor(),
                        contentDescription = stringResource(id = R.string.edit_hub)
                    )
                }
                IconButton(onClick = { showDeleteConfirm = true }) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_remove),
                        tint = MaterialTheme.colorScheme.error,
                        contentDescription = stringResource(id = R.string.delete_hub)
                    )
                }
            }

            if (hub.entries.isEmpty()) {
                LabelText(text = stringResource(id = R.string.empty_hub))
            }
            for (entry in hub.entries) {
                val node = entry.node ?: continue
                GenericRow(
                    navController = navController,
                    node = node,
                    onClick = { false },
                    type = "episode",
                    isExpanded = true,
                    showContextMenuButton = false,
                    onLongClick = { onRemoveEntry(entry) }
                )
            }
        } else {
            var i : Long = 0
            for (subObj in hub.hubs) {
                CanvasObjectView(
                    navController = navController,
                    canvasObject = subObj,
                    fillSize = 0.5f,
                    color= MaterialTheme.colorScheme.onSurface,
                    delay = 10 * i
                )
                i += 1
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(id = R.string.delete_hub)) },
            text = { Text(stringResource(id = R.string.delete_hub_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDeleteClicked()
                }) { Text(stringResource(id = R.string.delete_hub)) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(stringResource(id = R.string.cancel)) }
            }
        )
    }
}
