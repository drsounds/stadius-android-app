package se.stadius.app.ui.component;
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import se.stadius.app.R

@Composable
fun ShareButton(
    modifier : Modifier = Modifier,
    onClick: () -> Unit
) {
    BorderedButton(
        label=null,
        onClick = onClick,
        modifier = modifier
    ) {

        Icon(
            painter = painterResource(id = R.drawable.ic_share),
            tint = MaterialTheme.colorScheme.onSurface,
            contentDescription = "",
            modifier = Modifier.size(20.dp)
        )
        Text(
            stringResource(id = R.string.share),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}