package se.stadius.app.features.hub_sections

import GenericDialog
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import se.stadius.app.ui.component.ButtonRow
import se.stadius.app.ui.component.LabelText

/** Lets the user pick a [BlockTypes] entry before creating a new section or block. */
@Composable
fun BlockTypePickerDialog(
    title: String,
    onTypeSelected: (String) -> Unit,
    onDismissRequest: () -> Unit
) {
    GenericDialog(onDismissRequest = onDismissRequest) {
        Column(modifier = Modifier.padding(16.dp)) {
            LabelText(text = title, fontWeight = FontWeight.Bold)
            for ((type, label) in BlockTypes.ALL) {
                ButtonRow(label = label, onClick = { onTypeSelected(type) })
            }
        }
    }
}
