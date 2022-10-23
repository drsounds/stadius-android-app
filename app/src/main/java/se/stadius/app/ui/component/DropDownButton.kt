package se.stadius.app.ui.component

import androidx.compose.foundation.layout.size
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import se.stadius.app.R
import se.stadius.app.ui.component.SecondaryButton

@Composable
fun DropDownButton(
    modifier : Modifier = Modifier,
    label: String = "",
    expanded: Boolean = false,
    onDismissRequest: () -> Unit,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    SecondaryButton(
        modifier = modifier,
        label = null,
        onClick = onClick,
        disabled = false,
    ) {
        Text(
            label,
            fontWeight = FontWeight.Bold
        )
        Icon(
            painter = painterResource(id = R.drawable.expand_more),
            tint = contentColorFor(backgroundColor = MaterialTheme.colors.background),
            contentDescription = "expand",
            modifier = Modifier.size(20.dp)
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismissRequest
        ) {
            content()
        }
    }
}