package se.stadius.app.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import se.stadius.app.R

@Composable
fun ButtonRow(
    onClick: () -> Unit,
    label: String
) {
    Row(
        modifier=Modifier.clickable {
            onClick()
        }
    ) {
        Text(
            label,
            modifier = Modifier.weight(1f)
        )
        Text(">")
    }
}