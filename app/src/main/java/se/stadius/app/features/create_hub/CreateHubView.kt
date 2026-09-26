package se.stadius.app.features.create_hub

import GenericDialog
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import se.stadius.app.R
import se.stadius.app.ui.component.PrimaryButton
import se.stadius.app.ui.component.TextInput

@Composable
fun CreateHubView(
    onCreateHubClicked: (String, String) -> Unit,
    onDismissRequest: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    GenericDialog(onDismissRequest = onDismissRequest) {
        Column(modifier = Modifier.padding(16.dp)) {
            TextInput(value = name, onValueChange = { name = it })
            TextInput(value = description, onValueChange = { description = it })
            PrimaryButton(
                label = stringResource(id = R.string.create_hub),
                onClick = {
                    onCreateHubClicked(name, description)
                }
            )
        }
    }
}
