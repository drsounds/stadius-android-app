package se.stadius.app.ui.component

import se.stadius.app.ui.component.DropDownButton
import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import se.stadius.app.R
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import java.util.*


@SuppressLint("UnrememberedMutableState")
@Composable
fun SeasonListView(
    navController: NavController,
    url: String,
    seasons: List<Season>,
    episodes: List<Episode>,
    isVideo: Boolean = false,
    selectedSeasonId : String? = null,
    onSeasonChange : (String) -> Unit = {},
    mode : String = ""
) {

    var offset by remember { mutableStateOf(0f) }
    var expanded by remember { mutableStateOf(false) }
    var selectedIndex by remember {mutableStateOf(seasons.indexOf(seasons.find{s -> s.slug == selectedSeasonId}))}
    Column {
        // Only a season picker (buttons or dropdown) gets a header row; no label or divider lines.
        val showsPicker = seasons.isNotEmpty() &&
            (mode == "commercial" || (mode != "television" && seasons.count() >= 5))
        if (showsPicker) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (mode == "commercial") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(horizontal = 13.dp)
                    ) {
                        seasons.forEachIndexed { index, season ->
                            Button(
                                onClick = {
                                    selectedIndex = index
                                    onSeasonChange(season.slug)
                                    expanded = false
                                }
                            ) {
                                Text(
                                    seasons[selectedIndex].name,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1.0f))
                    Box(
                        modifier = Modifier.padding(13.dp)
                    ) {
                        var dropDownLabel = stringResource(id = R.string.season)
                        if (selectedIndex < seasons.size - 1 && selectedIndex > -1) {
                            dropDownLabel = seasons[selectedIndex].name
                        }
                        DropDownButton(
                            modifier = Modifier,
                            label = dropDownLabel,
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            onClick = {
                                expanded = true
                            }
                        ) {
                            seasons.forEachIndexed { index, season ->
                                DropdownMenuItem(
                                    text = {
                                        Text(season.name)
                                    },
                                    onClick = {
                                        selectedIndex = index
                                        onSeasonChange(season.slug)
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
        var i: Long = 0;
        for (season in seasons) {
            Log.v("season", season.name)
            Log.v("selectedSeasonId", selectedSeasonId!!)
            Log.v("mode", mode)
            val v = Log.v("seasonSlug", season.slug)
            if (season.slug == selectedSeasonId || mode == "television" || seasons.count() < 5) {
                Log.v("episodes", season.episodes.toString())
                if (mode == "television" || seasons.count() < 5) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 13.dp, end = 13.dp, top = 13.dp, bottom = 4.dp)
                    ) {
                        /*IconButton(onClick={
                           season.isExpanded = !season.isExpanded
                        }) {
                            if (season.isExpanded) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_arrow_up),
                                    "pause",
                                    modifier = Modifier.size(258.dp)
                                )
                            } else {
                                Icon(
                                    painter = painterResource(R.drawable.ic_arrow_down),
                                    "pause",
                                    modifier = Modifier.size(258.dp)
                                )
                            }
                        }*/
                        Text(season.name, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    }
                }
                for (episode in episodes) {
                    Log.v("Episode Row", episode.name)
                    AnimatedComponent(i * 10) {
                        GenericRow(
                            navController = navController,
                            node = episode,
                            isExpanded = true,
                            type = "episode",
                            isVideo = isVideo,
                            onClick = {
                                false
                            }
                        )
                    }
                    i += 1
                }
            }
        }
    }
}

