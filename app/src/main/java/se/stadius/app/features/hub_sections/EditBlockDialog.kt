package se.stadius.app.features.hub_sections

import GenericDialog
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import se.stadius.app.models.CanvasObject
import se.stadius.app.ui.component.LabelText
import se.stadius.app.ui.component.PrimaryButton
import se.stadius.app.ui.component.TextInput

data class BlockFormResult(
    val name: String,
    val description: String,
    val imageUrl: String,
    val body: String,
    val uri: String
)

/**
 * Add/edit form for one section or block (see [se.stadius.app.models.Hub.sections]),
 * shown after [BlockTypePickerDialog] for a new node or directly when editing
 * an existing one. Which fields it shows depends on [type] - the same
 * [se.stadius.app.models.CanvasObject.canvasObjectType] value
 * [se.stadius.app.ui.component.canvas.CanvasObjectView] dispatches on, so the
 * saved fields are exactly what that type's renderer reads.
 */
@Composable
fun EditBlockDialog(
    type: String,
    existing: CanvasObject? = null,
    onDismissRequest: () -> Unit,
    onSaveClicked: (BlockFormResult) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var imageUrl by remember { mutableStateOf(existing?._imageUrl ?: "") }
    var body by remember { mutableStateOf(existing?.body ?: "") }
    // A block never sets Node.type, so an unset uri falls back to
    // Node.uri's "stadius:_node:<slug>" default rather than blank - treat
    // that default as "no link set" instead of showing it as a real value.
    var uri by remember { mutableStateOf(existing?.uri?.takeUnless { it.startsWith("stadius:_node:") } ?: "") }

    GenericDialog(onDismissRequest = onDismissRequest) {
        Column(modifier = Modifier.padding(16.dp)) {
            LabelText(text = BlockTypes.label(type), fontWeight = FontWeight.Bold)

            TextInput(value = name, onValueChange = { name = it }, placeholder = { Text("Name") })

            when (type) {
                "image" -> {
                    TextInput(value = imageUrl, onValueChange = { imageUrl = it }, placeholder = { Text("Image URL") })
                }
                "blurb" -> {
                    TextInput(value = description, onValueChange = { description = it }, placeholder = { Text("Description") })
                    TextInput(value = imageUrl, onValueChange = { imageUrl = it }, placeholder = { Text("Image URL") })
                    TextInput(value = uri, onValueChange = { uri = it }, placeholder = { Text("Link (optional)") })
                }
                "button" -> {
                    TextInput(value = uri, onValueChange = { uri = it }, placeholder = { Text("Link") })
                }
                "html5" -> {
                    TextInput(value = body, onValueChange = { body = it }, placeholder = { Text("HTML") })
                }
                "card", "carousel", "plain", "block" -> {
                    TextInput(value = description, onValueChange = { description = it }, placeholder = { Text("Description") })
                }
                "drawing" -> {
                    // No editable content yet - DrawingCanvasObjectView has no
                    // renderer to feed. Name only, for now.
                }
            }

            PrimaryButton(
                label = "Save",
                onClick = {
                    onSaveClicked(BlockFormResult(name, description, imageUrl, body, uri))
                    onDismissRequest()
                }
            )
        }
    }
}
