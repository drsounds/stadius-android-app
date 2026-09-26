package se.stadius.app.features.browse

import GenericDialog
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import se.stadius.app.models.Hub
import se.stadius.app.ui.component.PrimaryButton
import se.stadius.app.ui.component.TextInput

/** Renames a hub and/or edits its description. */
@Composable
fun EditHubDialog(
    hub: Hub,
    onDismissRequest: () -> Unit,
    onSaveClicked: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(hub.name) }
    var description by remember { mutableStateOf(hub.description) }

    GenericDialog(onDismissRequest = onDismissRequest) {
        Column(modifier = Modifier.padding(16.dp)) {
            TextInput(value = name, onValueChange = { name = it })
            TextInput(value = description, onValueChange = { description = it })
            PrimaryButton(
                label = "Save",
                onClick = {
                    onSaveClicked(name, description)
                    onDismissRequest()
                }
            )
        }
    }
}
