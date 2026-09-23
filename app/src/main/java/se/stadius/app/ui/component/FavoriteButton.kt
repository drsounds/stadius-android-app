package se.stadius.app.ui.component

import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import getAccentColor
import se.stadius.app.R

@Composable
fun FavoriteButton(
    modifier : Modifier = Modifier,
    isFavorite: Boolean,
    onClick: () -> Unit
) {
    var color: Color? = null
    var label = stringResource(id = R.string.favorite)
    var icon = painterResource(id = R.drawable.favorite)
    if (isFavorite) {
        icon = painterResource(id = R.drawable.favorite_fill)
        label =  stringResource(id = R.string.following)
        color = getAccentColor()
    }
    SecondaryFilledButton(
        modifier = modifier,
        onClick = onClick
    ) {
        val tint = color ?: LocalContentColor.current
        Icon(
            painter = icon,
            tint = tint,
            contentDescription = "",
            modifier = Modifier.size(20.dp)
        )
        Text(label, color = tint)

    }
}
