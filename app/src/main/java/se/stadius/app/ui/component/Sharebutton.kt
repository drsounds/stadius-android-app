package se.stadius.app.ui.component;
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import se.stadius.app.R
import se.stadius.app.ui.component.SecondaryButton

@Composable
fun ShareButton(
    modifier : Modifier = Modifier,
    onClick: () -> Unit
) {
    SecondaryButton(
        label=null,
        onClick = onClick,
        modifier = modifier
    ) {

        Icon(
            painter = painterResource(id = R.drawable.ic_share),
            tint = contentColorFor(backgroundColor = MaterialTheme.colors.surface),
            contentDescription = "",
            modifier = Modifier.size(20.dp)
        )
        Text(
            stringResource(id = R.string.share),
            color = contentColorFor(backgroundColor = MaterialTheme.colors.surface),
        )
    }
}