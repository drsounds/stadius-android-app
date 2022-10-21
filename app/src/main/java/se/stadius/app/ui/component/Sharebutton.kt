package se.stadius.app.ui.component;
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import se.stadius.app.R
import se.stadius.app.ui.component.SecondaryButton

@Composable
fun ShareButton(
    modifier : Modifier = Modifier,
    onClick: () -> Unit
) {
    SecondaryButton(
        label= stringResource(id = R.string.share),
        onClick = onClick,
        modifier = modifier
    )
}