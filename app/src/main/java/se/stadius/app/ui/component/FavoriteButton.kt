package se.stadius.app.ui.component

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import se.stadius.app.R
import se.stadius.app.themeViewModel

@Composable
fun FavoriteButton(
    modifier : Modifier = Modifier,
    isFavorite: Boolean,
    onClick: () -> Unit
) {
    val colorScheme by themeViewModel.colorScheme.observeAsState()
    var color = contentColorFor(MaterialTheme.colors.surface)
    var label = stringResource(id = R.string.favorite)
    var icon = painterResource(id = R.drawable.favorite)
    if (isFavorite) {
        icon = painterResource(id = R.drawable.favorite_fill)
        label =  stringResource(id = R.string.following)
        color = Color.White //MaterialTheme.colors.primary // colorScheme!!.primaryColor
    }
    if (isFavorite) {
        PrimaryButton(
            modifier = modifier,
            onClick = onClick
        ) {
            Icon(
                painter = icon,
                tint = contentColorFor(backgroundColor = MaterialTheme.colors.primary),
                contentDescription = "",
                modifier = Modifier.size(20.dp)
            )
            Text(label, color = contentColorFor(backgroundColor = MaterialTheme.colors.primary))
        }
    } else {
        SecondaryButton(
            modifier = modifier,
            onClick = onClick
        ) {
            Icon(
                painter = icon,
                tint = color,
                contentDescription = "",
                modifier = Modifier.size(20.dp)
            )
            Text(label, color = contentColorFor(backgroundColor = MaterialTheme.colors.surface))
        }
    }
}