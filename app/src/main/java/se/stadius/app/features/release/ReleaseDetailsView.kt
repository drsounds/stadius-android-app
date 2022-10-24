package se.stadius.app.features.release


import se.stadius.app.ui.component.ShareButton
import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import se.stadius.app.R
import se.stadius.app.models.Release
import se.stadius.app.models.Season
import se.stadius.app.ui.component.*
import se.stadius.app.utils.navigateStadiusUri
import kotlin.time.ExperimentalTime

@ExperimentalTime
@SuppressLint("UnrememberedMutableState")
@Composable
fun ReleaseDetailsView(
    navController : NavController,
    release : Release,
    position: Long = 0,
    color: Color,   
    isFavorite: Boolean = false,
    onPlayButtonClicked: (Release, Long) -> Unit,
    onVibrantColorPaletteGenerated : (Palette?) -> Unit,
    onRefreshClicked: () -> Unit,
    onShareClicked: () -> Unit,
    onFavoriteReleaseClick: () -> Unit
) {
    val context = LocalContext.current
    GenericView(
        color = color,
        height = 48f,
        imageUrl = release.imageUrl,
        colorScheme = null,
        onBackClicked = {
                        navController.popBackStack()
        },
        onShareClicked = {
            onShareClicked()
        },
        onVibrantColorPaletteGenerated = {
            colors ->
            onVibrantColorPaletteGenerated(colors)
        }
    ) {
        var label = stringResource(R.string.play)
        if (!release.isPlayable) {
            label = stringResource(id = R.string.not_playable)
        }
        Column(
            modifier = Modifier.padding(13.dp)
        ) {
            //AnimatedComponent(0) {
            if (release.isPlayable) {
                FilledButton(
                    label = label,
                    onClick = {
                        onPlayButtonClicked(release, 0)
                    },
                    disabled = !release.isPlayable,
                    modifier = Modifier.fillMaxWidth(1f)
                )
            } else if (release.externalUrl != null && release.externalUrl!!.isNotEmpty() || release.externalUrl != null) {
                FilledButton(
                    label = "View (In external page)",
                    onClick = {
                        onPlayButtonClicked(release, 0)
                    },
                    modifier = Modifier.fillMaxWidth(1f)
                )
            }
            //}
        }

            //AnimatedComponent(0) {
                Text(
                    release.name,
                    modifier = Modifier
                        .padding(13.dp)
                        .clickable {
                            navigateStadiusUri(
                                navController,
                                release.uri!!,
                                context
                            )
                        },
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            //}

            //AnimatedComponent(0) {
                Row {
                    Text(
                        release.name,
                        modifier = Modifier.padding(13.dp),
                        fontSize = 18.sp
                    )
                }
            //}


        //AnimatedComponent(0) {
            HtmlText(html = release.description,
                color = contentColorFor(
                    backgroundColor = MaterialTheme.colors.surface.copy(0.8f)
                ),
                modifier = Modifier.padding(13.dp)
            )
        //}
        Row(
            modifier = Modifier.padding(13.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            //AnimatedComponent(0) {
                FavoriteButton(
                    isFavorite = isFavorite,
                    onClick = onFavoriteReleaseClick,
                    modifier = Modifier.weight(1f)
                )
                ShareButton(
                    onClick = onShareClicked,
                    modifier = Modifier.weight(1f)
                )
            //}
        }
        //AnimatedComponent(0) {
            Row(modifier = Modifier.padding(13.dp)) {
                Column {
                    Text(
                        stringResource(R.string.published),
                        modifier = Modifier.padding(0.dp),
                        color = Color(1f, 1f, 1f, 0.4f)
                    )
                    DateDisplay(date = release.published)
                }
            }
        //}
        }
        TrackListView(
            navController,
            tracks = release.tracks
        )
        Spacer(modifier = Modifier.height(100.dp))
    }
}