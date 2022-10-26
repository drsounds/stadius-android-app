package se.stadius.app.ui.component

import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.material.color.MaterialColors
import se.stadius.app.R
import se.stadius.app.features.theme.ThemeViewModel

@Composable
fun FollowButton(
    modifier : Modifier = Modifier,
    isFollowing: Boolean,
    onClick: () -> Unit,
    themeViewModel: ThemeViewModel = viewModel()
) {
    var color = MaterialTheme.colorScheme.onSurface
    var label = stringResource(id = R.string.follow)
    var icon = painterResource(id = R.drawable.add_circle)
    if (isFollowing) {
        icon = painterResource(id = R.drawable.check)
        label = stringResource(id = R.string.following)
        color = MaterialTheme.colorScheme.tertiary
    }
    BorderedButton(
        modifier = modifier,
        onClick = onClick,
        isActive = isFollowing
    ) {
        Icon(
            painter = icon,
            tint = color,
            contentDescription = "",
            modifier = Modifier.size(20.dp)
        )
        Text(label, color = color)
    }
}