package se.stadius.app.ui.component

import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import se.stadius.app.R

@Composable
fun FavoriteButton(
    modifier : Modifier = Modifier,
    isFavorite: Boolean,
    onClick: () -> Unit
) {
    var label = stringResource(id = R.string.save)
    if (isFavorite) {
        label = stringResource(id = R.string.saved)
    }
    SecondaryButton(
        label = label,
        onClick=onClick,
        modifier = modifier,
    )
}