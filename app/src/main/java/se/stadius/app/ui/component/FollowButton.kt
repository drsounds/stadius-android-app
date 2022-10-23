package se.stadius.app.ui.component

import android.content.Context
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import se.stadius.app.R
import se.stadius.app.features.theme.ThemeViewModel

@Composable
fun FollowButton(
    modifier : Modifier = Modifier,
    isFollowing: Boolean,
    onClick: () -> Unit,
    themeViewModel: ThemeViewModel = viewModel()
) {
    val colorScheme by themeViewModel.colorScheme.observeAsState()
    var color = MaterialTheme.colors.surface
    var label = stringResource(id = R.string.follow)
    var icon = painterResource(id = R.drawable.add_circle)
    if (isFollowing) {
        icon = painterResource(id = R.drawable.check)
        label =  stringResource(id = R.string.following)
        color = colorScheme!!.primaryColor
    }
    if (isFollowing) {

        PrimaryButton(
            onClick = onClick,
            modifier = modifier
        ) {
            Icon(
                painter = icon,
                tint = contentColorFor(backgroundColor = MaterialTheme.colors.primary),
                contentDescription = ""
            )
            Text(label, color = contentColorFor(backgroundColor = MaterialTheme.colors.surface))
        }
    } else {
        SecondaryButton(
            modifier = modifier,
            onClick = onClick
        ) {
            Icon(
                painter = icon,
                tint = color,
                contentDescription = ""
            )
            Text(label, color = contentColorFor(backgroundColor = MaterialTheme.colors.surface))
        }

    }
}