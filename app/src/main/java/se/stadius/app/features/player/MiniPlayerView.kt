package se.stadius.app.ui.views

import android.annotation.SuppressLint
import android.media.session.PlaybackState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.R
import se.stadius.app.models.Enclosure
import se.stadius.app.models.Node
import se.stadius.app.models.Playable
import se.stadius.app.models.PlayerItem
import se.stadius.app.playerViewModel
import se.stadius.app.ui.component.WebImage
import se.stadius.app.utils.colorFromHTML


@ExperimentalCoilApi
@SuppressLint("UnrememberedMutableState")
@Composable
fun MiniPlayerView(
    navController: NavController,
    playbackState: Int,
    playable: Playable,
    playableContext: Node?,
    color: Color,
    foreColor: Color,
    duration: Long,
    position: Long,
    onTogglePlayPause : () -> Unit,
    onClose: () -> Unit,
    onSkipBack15 : () -> Unit,
    onSkipForward15 : () -> Unit,
    onVibrantPaletteReceived : (Palette?) -> Unit
) {
    Column(
        modifier = Modifier
            .padding(0.dp)
            .shadow(25.dp)
            .clip(RoundedCornerShape(9.dp))
            .height(50.dp)
            .fillMaxWidth(1f)
            .background(color)
            .padding(0.dp)
            .clickable {
                navController.navigate("player")
            }

    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            WebImage(
                url = playable.imageUrl!!,
                onVibrantPaletteReceived = { colors ->
                    onVibrantPaletteReceived(colors)
                }
            )
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .padding(0.dp)
                    .weight(1f)
            ) {
                Text(
                    playable.name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = foreColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Text(
                    playableContext!!.name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = foreColor,
                    fontSize = 8.sp,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )


            }
            /*IconButton(onClick = {
                onSkipBack15()
            }) {
                Icon(
                    painter=painterResource(R.drawable.ic_skip_back_15),
                    "skip_back_15",
                    tint = foreColor,
                    modifier=Modifier.size(35.dp)
                )
            }*/
            IconButton(onClick = {
                onTogglePlayPause()
            }) {
                if (playbackState == PlaybackState.STATE_PLAYING) {
                    Icon(
                        painter= painterResource(R.drawable.ic_pause),
                        "pause",
                        tint = foreColor,
                        modifier=Modifier.size(38.dp)
                    )
                } else {
                    Icon(
                        painter= painterResource(R.drawable.ic_play),
                        "play",
                        tint = foreColor,
                        modifier=Modifier.size(38.dp)
                    )
                }
            }
            /*IconButton(onClick = {
                onSkipForward15()
            }) {
                Icon(
                    painter=painterResource(R.drawable.ic_skip_forward_15),
                    "skip_forward_15",
                    tint = foreColor,
                    modifier=Modifier.size(35.dp)
                )
            }*/
        }
        if (duration > 0 && position > 0) {
            LinearProgressIndicator(
                progress = position.toFloat() / duration.toFloat(),
                modifier = Modifier.weight(0.15f)
            )
        }
    }

}