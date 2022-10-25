package se.stadius.app.features.segment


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
import se.stadius.app.models.Segment
import se.stadius.app.models.Season
import se.stadius.app.ui.component.*
import se.stadius.app.utils.navigateStadiusUri
import kotlin.time.ExperimentalTime

@ExperimentalTime
@SuppressLint("UnrememberedMutableState")
@Composable
fun SegmentDetailsView(
    navController : NavController,
    segment : Segment,
    position: Long = 0,
    color: Color?,
    season: Season? = null,
    selectedSeasonId : String,
    onSeasonIdSelected: (String) -> Unit,
    isFavorite: Boolean = false,
    onPlayButtonClicked: (Segment, Long) -> Unit,
    onVibrantColorPaletteGenerated : (Palette?) -> Unit,
    onRefreshClicked: () -> Unit,
    onShareClicked: () -> Unit,
    onFavoriteButtonClick: () -> Unit
) {
    val context = LocalContext.current
    var imageUrl : String? = segment.imageUrl
    var headerImageUrl: String? = segment.headerImageUrl

    if (segment.isVideo) {
        headerImageUrl = imageUrl
        imageUrl = null
    }
    GenericView(
        color = color,
        height = 48f,
        headerImageUrl = headerImageUrl,
        imageUrl = imageUrl,
        colorScheme = null,
        onVibrantColorPaletteGenerated = {
                colors ->
            onVibrantColorPaletteGenerated(colors)
        },
        onBackClicked = {
            navController.popBackStack()
        },
        onShareClicked = {
            onShareClicked()
        }
    ) {
        Column(
            modifier = Modifier.padding(13.dp)
        ) {
            //AnimatedComponent(0) {

            var label = stringResource(id = R.string.play)
            if (segment.isPlayable) {
                FilledButton(
                    label = label,
                    onClick = {
                        onPlayButtonClicked(segment, 0)
                    },

                    modifier = Modifier.fillMaxWidth(1f)
                )
            } else if (segment.externalUrl != null) {
                FilledButton(
                    label = "Open (external window)",
                    onClick = {
                        onPlayButtonClicked(segment, 0)
                    }
                )
            } else if (segment.enclosure?.externalUrl != null) {
                FilledButton(
                    label = "Open (external window)",
                    onClick = {
                        onPlayButtonClicked(segment, 0)
                    }
                )
            }
            //}

        if (segment.creative != null) {
                //AnimatedComponent(0) {
                LabelText(
                    text = segment.creative!!.name,
                    modifier = Modifier
                        .padding(13.dp)
                        .clickable {
                            navigateStadiusUri(
                                navController,
                                segment.creative!!.uri,
                                context
                            )
                        },
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                //}
            }
        }
        //AnimatedComponent(0) {
        Row {
            LabelText(
                text = segment.name,
                modifier = Modifier.padding(13.dp),
                color = contentColorFor(MaterialTheme.colors.surface),
                fontSize = 18.sp
            )
        }
        //}

        //AnimatedComponent(0) {
        HtmlText(html = segment.description,
            color = contentColorFor(MaterialTheme.colors.surface),
            modifier = Modifier.padding(13.dp)
        )
        //}

        Column(
            modifier = Modifier.padding(13.dp)
        ) {
            //AnimatedComponent(0) {
            FavoriteButton(
                onClick = onFavoriteButtonClick,
                isFavorite = isFavorite,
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
                    modifier = Modifier.padding(0.dp),
                    text = stringResource(R.string.published),
                    color = contentColorFor(MaterialTheme.colors.surface)
                )
                DateDisplay(
                    date = segment.published,
                    color = contentColorFor(MaterialTheme.colors.surface)
                )
            }
        }
        //}
    }
}
