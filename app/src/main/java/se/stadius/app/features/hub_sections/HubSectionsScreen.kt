package se.stadius.app.features.hub_sections

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import getForegroundColor
import se.stadius.app.R
import se.stadius.app.models.CanvasObject
import se.stadius.app.ui.component.LabelText

/**
 * Editor for a hub's own [se.stadius.app.models.Hub.sections]: add, edit,
 * delete and reorder sections, and - one level deeper - the blocks nested
 * inside each one. Reached from [se.stadius.app.features.browse.BrowseView]'s
 * editable toolbar, own hubs only.
 */
@Composable
fun HubSectionsScreen(navController: NavController, model: HubSectionsViewModel = viewModel()) {
    val context = LocalContext.current
    val status by model.status.observeAsState(0)
    val sections by model.sections.observeAsState(mutableListOf())

    var expandedSectionId by remember { mutableStateOf<String?>(null) }

    var pickingSectionType by remember { mutableStateOf(false) }
    var creatingSectionType by remember { mutableStateOf<String?>(null) }
    var editingSection by remember { mutableStateOf<CanvasObject?>(null) }
    var deletingSectionId by remember { mutableStateOf<String?>(null) }

    // Blocks are addressed by (sectionId, block) since a block's id alone
    // isn't enough to find which section's `objects` list it lives in.
    var pickingBlockTypeFor by remember { mutableStateOf<String?>(null) }
    var creatingBlock by remember { mutableStateOf<Pair<String, String>?>(null) } // sectionId to type
    var editingBlock by remember { mutableStateOf<Pair<String, CanvasObject>?>(null) }
    var deletingBlock by remember { mutableStateOf<Pair<String, String>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LabelText(
                text = "Sections",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { pickingSectionType = true }) {
                Icon(
                    painter = painterResource(id = R.drawable.add_circle),
                    tint = getForegroundColor(),
                    contentDescription = "Add section"
                )
            }
        }

        if (status == 200 && sections.isEmpty()) {
            LabelText(text = "This hub has no sections yet - tap + to add one.")
        }

        for (section in sections) {
            SectionRow(
                section = section,
                expanded = expandedSectionId == section.id,
                onToggleExpand = {
                    expandedSectionId = if (expandedSectionId == section.id) null else section.id
                },
                onEdit = { editingSection = section },
                onDelete = { deletingSectionId = section.id },
                onMoveUp = { model.moveSection(section.id, -1, context) },
                onMoveDown = { model.moveSection(section.id, 1, context) },
                onAddBlock = { pickingBlockTypeFor = section.id },
                onEditBlock = { block -> editingBlock = section.id to block },
                onDeleteBlock = { block -> deletingBlock = section.id to block.id },
                onMoveBlockUp = { block -> model.moveBlock(section.id, block.id, -1, context) },
                onMoveBlockDown = { block -> model.moveBlock(section.id, block.id, 1, context) }
            )
        }

        Spacer(modifier = Modifier.padding(bottom = 80.dp))
    }

    if (pickingSectionType) {
        BlockTypePickerDialog(
            title = "Add section",
            onTypeSelected = { type ->
                pickingSectionType = false
                creatingSectionType = type
            },
            onDismissRequest = { pickingSectionType = false }
        )
    }

    creatingSectionType?.let { type ->
        EditBlockDialog(
            type = type,
            onDismissRequest = { creatingSectionType = null },
            onSaveClicked = { result -> model.addSection(type, result, context) }
        )
    }

    editingSection?.let { section ->
        EditBlockDialog(
            type = section.canvasObjectType,
            existing = section,
            onDismissRequest = { editingSection = null },
            onSaveClicked = { result -> model.updateSection(section.id, result, context) }
        )
    }

    deletingSectionId?.let { sectionId ->
        AlertDialog(
            onDismissRequest = { deletingSectionId = null },
            title = { Text("Delete section") },
            text = { Text("Delete this section and any blocks inside it? This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    model.deleteSection(sectionId, context)
                    deletingSectionId = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deletingSectionId = null }) { Text("Cancel") }
            }
        )
    }

    pickingBlockTypeFor?.let { sectionId ->
        BlockTypePickerDialog(
            title = "Add block",
            onTypeSelected = { type ->
                pickingBlockTypeFor = null
                creatingBlock = sectionId to type
            },
            onDismissRequest = { pickingBlockTypeFor = null }
        )
    }

    creatingBlock?.let { (sectionId, type) ->
        EditBlockDialog(
            type = type,
            onDismissRequest = { creatingBlock = null },
            onSaveClicked = { result -> model.addBlock(sectionId, type, result, context) }
        )
    }

    editingBlock?.let { (sectionId, block) ->
        EditBlockDialog(
            type = block.canvasObjectType,
            existing = block,
            onDismissRequest = { editingBlock = null },
            onSaveClicked = { result -> model.updateBlock(sectionId, block.id, result, context) }
        )
    }

    deletingBlock?.let { (sectionId, blockId) ->
        AlertDialog(
            onDismissRequest = { deletingBlock = null },
            title = { Text("Delete block") },
            text = { Text("Delete this block? This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    model.deleteBlock(sectionId, blockId, context)
                    deletingBlock = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deletingBlock = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SectionRow(
    section: CanvasObject,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onAddBlock: () -> Unit,
    onEditBlock: (CanvasObject) -> Unit,
    onDeleteBlock: (CanvasObject) -> Unit,
    onMoveBlockUp: (CanvasObject) -> Unit,
    onMoveBlockDown: (CanvasObject) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
                LabelText(text = BlockTypes.label(section.canvasObjectType), color = MaterialTheme.colorScheme.primary)
                LabelText(text = section.name.ifBlank { "(untitled)" }, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = onMoveUp) {
                Icon(painterResource(id = R.drawable.ic_arrow_up), tint = getForegroundColor(), contentDescription = "Move up")
            }
            IconButton(onClick = onMoveDown) {
                Icon(painterResource(id = R.drawable.ic_arrow_down), tint = getForegroundColor(), contentDescription = "Move down")
            }
            IconButton(onClick = onEdit) {
                Icon(painterResource(id = R.drawable.ic_edit), tint = getForegroundColor(), contentDescription = "Edit section")
            }
            IconButton(onClick = onDelete) {
                Icon(painterResource(id = R.drawable.ic_remove), tint = MaterialTheme.colorScheme.error, contentDescription = "Delete section")
            }
        }
        Row(modifier = Modifier.padding(start = 8.dp)) {
            LabelText(
                text = if (expanded) "Hide blocks (${section.objects.size})" else "Show blocks (${section.objects.size})",
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickableText(onToggleExpand)
            )
            Spacer(modifier = Modifier.width(16.dp))
            LabelText(
                text = "+ Add block",
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickableText(onAddBlock)
            )
        }
        if (expanded) {
            Column(modifier = Modifier.padding(start = 24.dp, top = 4.dp)) {
                for (block in section.objects) {
                    BlockRow(
                        block = block,
                        onEdit = { onEditBlock(block) },
                        onDelete = { onDeleteBlock(block) },
                        onMoveUp = { onMoveBlockUp(block) },
                        onMoveDown = { onMoveBlockDown(block) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BlockRow(
    block: CanvasObject,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            LabelText(text = BlockTypes.label(block.canvasObjectType), fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
            LabelText(text = block.name.ifBlank { "(untitled)" })
        }
        IconButton(onClick = onMoveUp) {
            Icon(painterResource(id = R.drawable.ic_arrow_up), tint = getForegroundColor(), contentDescription = "Move up")
        }
        IconButton(onClick = onMoveDown) {
            Icon(painterResource(id = R.drawable.ic_arrow_down), tint = getForegroundColor(), contentDescription = "Move down")
        }
        IconButton(onClick = onEdit) {
            Icon(painterResource(id = R.drawable.ic_edit), tint = getForegroundColor(), contentDescription = "Edit block")
        }
        IconButton(onClick = onDelete) {
            Icon(painterResource(id = R.drawable.ic_remove), tint = MaterialTheme.colorScheme.error, contentDescription = "Delete block")
        }
    }
}

private fun Modifier.clickableText(onClick: () -> Unit): Modifier =
    clickable(onClick = onClick).padding(4.dp)
