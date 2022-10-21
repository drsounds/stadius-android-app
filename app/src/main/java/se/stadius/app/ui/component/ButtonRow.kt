package se.stadius.app.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import se.stadius.app.R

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
        Text(
            label,
            modifier = Modifier.weight(1f)
        )
        Text(">")
    }
}