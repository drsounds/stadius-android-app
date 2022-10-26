package se.stadius.app.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ButtonRow(
    onClick: () -> Unit,
    label: String
) {
    Row(

        modifier=Modifier.padding(13.dp).clickable {
            onClick()
        }
    ) {
        LabelText(
            text = label,
            modifier = Modifier.weight(1f)
        )
        LabelText(text = ">")
    }
}