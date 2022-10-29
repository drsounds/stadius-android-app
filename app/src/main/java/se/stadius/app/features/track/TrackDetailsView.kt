package se.stadius.app.features.track


import se.stadius.app.ui.component.ShareButton
import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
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
import getForegroundColor
import se.stadius.app.R
import se.stadius.app.models.Track
import se.stadius.app.ui.component.*
import se.stadius.app.utils.navigateStadiusUri
import kotlin.time.ExperimentalTime

@ExperimentalTime
@SuppressLint("UnrememberedMutableState")
@Composable
fun TrackDetailsView(
    navController : NavController,
    track : Track,
    color: Color,   
    isFavorite: Boolean = false,
    onPlayButtonClicked: (Track, Long) -> Unit,
    onVibrantColorPaletteGenerated : (Palette?) -> Unit,
    onShareClicked: () -> Unit,
    onFavoriteTrackClick: () -> Unit
) {
    val context = LocalContext.current
    GenericView(
        color = color,
        height = 48f,
        imageUrl = track.imageUrl,
        headerImageUrl = track.headerImageUrl,
        colorScheme = null,
        onBackClicked = {
                        navController.popBackStack()
        },
        onShareClicked = {
            onShareClicked()
        },
        onImageVibrantColorPaletteGenerated = {
            colors ->
            onVibrantColorPaletteGenerated(colors)
        }
    ) {
        var label = stringResource(R.string.play)
        if (!track.isPlayable) {
            label = stringResource(id = R.string.not_playable)
        }
        Column(
            modifier = Modifier.padding(13.dp)
        ) {
            //AnimatedComponent(0) {
            if (track.isPlayable) {
                FilledButton(
                    label = label,
                    onClick = {
                        onPlayButtonClicked(track, 0)
                    },
                    disabled = !track.isPlayable,
                    modifier = Modifier.fillMaxWidth(1f)
                )
            } else if (track.externalUrl != null && track.externalUrl!!.isNotEmpty() || track.externalUrl != null) {
                FilledButton(
                    label = "View (In external page)",
                    onClick = {
                        onPlayButtonClicked(track, 0)
                    },
                    modifier = Modifier.fillMaxWidth(1f)
                )
            }
            //}
        }

            //AnimatedComponent(0) {
                LabelText(
                    text = track.name,
                    modifier = Modifier
                        .padding(13.dp)
                        .clickable {
                            navigateStadiusUri(
                                navController,
                                track.uri,
                                context
                            )
                        },
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            //}

            //AnimatedComponent(0) {
                Row {
                    LabelText(
                        text = track.name,
                        modifier = Modifier.padding(13.dp),
                        fontSize = 18.sp
                    )
                }
            //}


        //AnimatedComponent(0) {
            HtmlText(html = track.description,
                color = contentColorFor(
                    backgroundColor = getForegroundColor().copy(0.8f)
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
                    onClick = onFavoriteTrackClick,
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
                    LabelText(
                        text = stringResource(R.string.published),
                        modifier = Modifier.padding(0.dp),
                        color = Color(1f, 1f, 1f, 0.4f)
                    )
                    DateDisplay(date = track.published)
                }
            }
        //}
        Spacer(modifier = Modifier.height(100.dp))
    }
}