package se.stadius.app.features.playlist


import android.annotation.SuppressLint
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import java.util.Base64
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.R
import se.stadius.app.models.Episode
import se.stadius.app.models.Playlist
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import se.stadius.app.ui.component.*
import se.stadius.app.utils.navigateStadiusUri
import kotlin.time.ExperimentalTime

@ExperimentalTime
@ExperimentalCoilApi
@SuppressLint("UnrememberedMutableState")
@ExperimentalAnimationApi
@Composable
fun PlaylistView(
    navController : NavController,
    playlist: Playlist,
    onPlayButtonClicked: () -> Unit,
    onFavoriteButtonClick: () -> Unit,
    isFavorite: Boolean,
    onShareClicked: () -> Unit,
    onVibrantColorPaletteGenerated: (Palette?) -> Unit
) {
    val verticalScrollState = rememberScrollState()
    val context = LocalContext.current
    GenericView(
        color = playlist.color,
        height = 48f,
        imageUrl = null,
        colorScheme = null,
        onVibrantColorPaletteGenerated = {
            colors ->
            onVibrantColorPaletteGenerated(colors)
        },
        onShareClicked = {
             onShareClicked()
        },
        onBackClicked = {
            navController.popBackStack()
        }
    ) {
        Column(
            modifier = Modifier.padding(3.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            AnimatedComponent(0) {
                GenericHeader(
                    name = null,
                    imageUrl = playlist.imageUrl,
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
                            onPlayButtonClicked()
                        },

                        modifier = Modifier.fillMaxWidth(1f)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(13.dp)
            ) {
                AnimatedComponent(0) {
                    FavoriteButton(
                        onClick = onFavoriteButtonClick,
                        isFavorite = isFavorite
                    )
                }
            }

             AnimatedComponent(0) {
                Row {
                    Text(
                        playlist.name,
                        modifier = Modifier.padding(13.dp),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            if (playlist.description != null) {
                AnimatedComponent(0) {
                    HtmlText(
                        html = playlist.description!!,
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
                        DateDisplay(date = playlist.published)
                    }
                }
            }
            Column(
                modifier = Modifier.verticalScroll(verticalScrollState).fillMaxHeight(1f)
            ) {
                for (playlistEntry in playlist.items) {
                    if (playlistEntry.node != null) {
                        val node = playlistEntry.node!!
                        ItemRow(
                            navController = navController,
                            name = node.name,
                            description = node.description,
                            uri = node.uri!!,
                            imageUrl = node.imageUrl,
                            position = 0,
                            duration = 0,
                            type = node.type,
                            url = "",
                            creators = node.creators,
                            collection = node.collection,
                            playlist = null,
                            published = null,
                            id = node.id,
                            showUrl = "",
                            isExpanded = true,
                            enclosure = null
                        )
                    }
                }
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}