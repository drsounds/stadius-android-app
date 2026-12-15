package se.stadius.app.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import se.stadius.app.R

@Composable
@ReadOnlyComposable
fun stringByResource(string: String) : String {
    return when (string) {
        "segment" -> stringResource(id = R.string.segment)
        "episode" -> stringResource(id = R.string.episode)
        "all" -> stringResource(id = R.string.all)
        "music" -> stringResource(id = R.string.music)
        "playlist" -> stringResource(id = R.string.playlist)
        "show" -> stringResource(id = R.string.show)
        "season" -> stringResource(id = R.string.season)
        "history" -> stringResource(id = R.string.history)
        else -> string
    }

}