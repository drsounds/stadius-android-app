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
    Button(
        onClick=onClick,
        modifier = modifier
    ) {
        if (isFavorite) {
            Text(
                stringResource(id = R.string.saved)
            )
        } else {
            Text(
                stringResource(id = R.string.save)
            )
        }
    }
}