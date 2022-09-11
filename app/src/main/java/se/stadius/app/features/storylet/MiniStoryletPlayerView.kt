package se.stadius.app.features.storylet

import android.annotation.SuppressLint
import android.media.session.PlaybackState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.R
import se.stadius.app.models.Enclosure
import se.stadius.app.models.PlayerItem
import se.stadius.app.playerViewModel
import se.stadius.app.ui.component.WebImage
import se.stadius.app.utils.colorFromHTML
import se.stadius.app.utils.navigateStadiusUri


@ExperimentalCoilApi
@SuppressLint("UnrememberedMutableState")
@Composable
fun MiniStoryletPlayerView(
    navController: NavController,
    playbackState: Int,
    item: PlayerItem,
    color: Color,
    duration: Int,
    position: Int,
    onTogglePlayPause : () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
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
                navigateStadiusUri(
                    navController,
                    item.uri,
                    context
                )
            }

    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                onClose()
            }) {
                Icon(
                    painter = painterResource(android.R.drawable.ic_menu_close_clear_cancel),
                    "close",
                    modifier = Modifier.size(258.dp)
                )
            }
            WebImage(
                url = item.imageUrl
            )
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .padding(0.dp)
                    .weight(1f)
            ) {
                Text(item.name, fontSize=10.sp, modifier=Modifier.padding(5.dp))

                Text(item.contextName, fontSize=10.sp, modifier=Modifier.padding(5.dp))


            }
            IconButton(onClick = {
                onTogglePlayPause()
            }) {
                if (playbackState == PlaybackState.STATE_PLAYING) {
                    Icon(
                        painter= painterResource(R.drawable.ic_pause),
                        "pause",
                        modifier=Modifier.size(258.dp)
                    )
                } else {
                    Icon(
                        painter= painterResource(R.drawable.ic_play),
                        "play",
                        modifier=Modifier.size(258.dp)
                    )
                }
            }
        }
        if (duration > 0 && position > 0) {
            LinearProgressIndicator(
                progress = position.toFloat() / duration.toFloat(),
                modifier = Modifier.weight(0.15f)
            )
        }
    }

}