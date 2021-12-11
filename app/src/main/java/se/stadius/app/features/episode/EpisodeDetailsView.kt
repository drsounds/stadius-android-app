package se.stadius.app.ui

import android.annotation.SuppressLint
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import java.util.Base64
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.AppState
import se.stadius.app.R
import se.stadius.app.models.Episode
import se.stadius.app.models.Node
import se.stadius.app.models.Show
import se.stadius.app.ui.component.*
import se.stadius.app.utils.navigateStadiusUri

@ExperimentalCoilApi
@SuppressLint("UnrememberedMutableState")
@ExperimentalAnimationApi
@Composable
fun EpisodeDetailsView(
    navController : NavController,
    episode : Episode,
    show: Show,
    color: Color,
    selectedSeasonId : String,
    onSeasonIdSelected: (String) -> Unit,
    isSaved: Boolean = false,
    onPlayButtonClicked: (Episode) -> Unit,
    onVibrantColorPaletteGenerated : (Palette?) -> Unit,
    onSaveEpisodeClick: () -> Unit
) {
    val context = LocalContext.current
    GenericView(
        color = color,
        height = 48f,
        imageUrl = null,
        colorScheme = null,
        onVibrantColorPaletteGenerated = {
            colors ->
            onVibrantColorPaletteGenerated(colors)
        }
    ) {
        Row(
            modifier=Modifier.height(80.dp)
        ) {

        }
        Column(
            modifier = Modifier.padding(3.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            AnimatedComponent(0) {
                GenericHeader(
                    name = null,
                    imageUrl = episode.imageUrl,
                    onVibrantColorPaletteGenerated = { colors ->
                        onVibrantColorPaletteGenerated(colors)
                    }
                )
            }
            Column(
                modifier = Modifier.padding(13.dp)
            ) {
                AnimatedComponent(0) {
                   PrimaryButton(
                        label = stringResource(R.string.play),
                        onClick = {
                            onPlayButtonClicked(episode)
                        },

                        modifier = Modifier.fillMaxWidth(1f)
                    )
                }
            }
            Row {
                IconButton(
                    onClick = {
                        onSaveEpisodeClick()
                    },
                ) {

                    if (isSaved) {
                        Icon(
                            painter= painterResource(R.drawable.ic_heart_fill),
                            "heart_fill",
                            modifier = Modifier.size(128.dp)
                        )
                    } else {
                        Icon(
                            painter= painterResource(R.drawable.ic_heart),
                            "heart_fill",
                            modifier = Modifier.size(128.dp)
                        )
                    }
                }
            }

            if (show.name != null) {
                AnimatedComponent(0) {
                    Text(
                        show!!.name!!,
                        modifier = Modifier
                            .padding(13.dp)
                            .clickable {
                                navigateStadiusUri(
                                    navController,
                                    show!!.uri!!,
                                    context
                                )
                            },
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
            if (episode.name != null) {
                AnimatedComponent(0) {
                    Row {
                        Text(
                            episode.name + " · ? min",
                            modifier = Modifier.padding(13.dp),
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }

            if (episode.description != null) {
                AnimatedComponent(0) {
                    Text(
                        episode.description,
                        color = Color(1f, 1f, 1f, 0.9f),
                        modifier = Modifier.padding(13.dp)
                    )
                }
            }
            AnimatedComponent(0) {
                Row(modifier = Modifier.padding(13.dp)) {
                    Column {
                        Text(
                            stringResource(R.string.published),
                            modifier = Modifier.padding(0.dp),
                            color = Color(1f, 1f, 1f, 0.4f)
                        )
                        DateDisplay(date = episode.published)
                    }
                }
            }

            if (show != null) {
                SeasonListView(
                    navController,
                    url = show!!.url!!,
                    seasons = show!!.seasons,
                    selectedSeasonId = selectedSeasonId,
                    onSeasonChange = { sId ->
                        onSeasonIdSelected(sId)
                    }
                )
            }
        }
    }
}