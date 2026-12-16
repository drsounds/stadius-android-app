package se.stadius.app.features.settings

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import getForegroundColor
import se.stadius.app.R
import se.stadius.app.cast.Cast
import androidx.compose.ui.platform.LocalContext

/**
 * Slim bar on top of the screens: a search icon at the top left that opens the search view
 * ([onSearch], Space Play, on every screen but the player), and on the bottom navigation tabs
 * ([showSettings]) the Cast button and a cog opening Settings at the right.
 */
@Composable
fun SettingsCogBar(onClick: () -> Unit, onSearch: (() -> Unit)? = null, showSettings: Boolean = true) {
    Row(
        modifier = Modifier
            .fillMaxWidth(1f)
            .statusBarsPadding()
    ) {
        if (onSearch != null) {
            IconButton(onClick = onSearch) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_search),
                    contentDescription = stringResource(R.string.search_open),
                    tint = getForegroundColor()
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        if (showSettings) {
            // The Cast button, where the app casts (Space Play) and there's a device to cast to.
            Cast.controller(LocalContext.current)?.CastButton(tint = getForegroundColor())
            IconButton(onClick = onClick) {
                Icon(
                    painter = painterResource(id = R.drawable.settings),
                    contentDescription = stringResource(R.string.settings),
                    tint = getForegroundColor()
                )
            }
        }
    }
}
