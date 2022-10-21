package se.stadius.app.ui.component

import android.annotation.SuppressLint
import android.graphics.ColorSpace
import android.util.Log
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role.Companion.Button
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import kotlinx.coroutines.launch
import okhttp3.Dispatcher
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
    selectedSeasonId : String? = null,
    onSeasonChange : (String) -> Unit = {},
    mode : String = ""
) {

    var offset by remember { mutableStateOf(0f) }
    var expanded by remember { mutableStateOf(false) }
    var selectedIndex by remember {mutableStateOf(seasons.indexOf(seasons.find{s -> s.slug == selectedSeasonId}))}
    Column {
        if (mode != "television") {
            Divider(color = Color(1f, 1f, 1f, 0.1f), thickness = 1.dp)
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.season),
                        modifier = Modifier.padding(13.dp),
                        fontSize = 19.sp,
                        color = Color(1f, 1f, 1f, 0.5f)
                    )
                    /*if ("${season.id}" == "${currentSeasonId.value}") {
                Button(
                    onClick = {
                        currentSeasonId.value = season.id
                    },
                    modifier = Modifier
                        .padding(13.dp)
                ) {
                    Text(season.name)
                }
            } else {
                OutlinedButton(
                    onClick = {
                        currentSeasonId.value = season.id
                    },
                    modifier = Modifier
                        .padding(13.dp)
                ) {
                    Text(season.name)
                }
            }*/
                    if (seasons.count() > 0) {
                        if (mode == "commercial") {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                /*modifier = Modifier.scrollable(
                            state = rememberScrollableState { delta ->
                                offset += delta
                                delta
                            }
                        )*/

                            ) {
                                seasons.forEachIndexed { index, season ->
                                    Button(
                                        onClick = {
                                            selectedIndex = index
                                            if (season.slug != null) {
                                                onSeasonChange(season.slug!!)
                                            }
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
                        } else if (mode == "television") {
                        } else {
                            Spacer(modifier = Modifier.weight(1.0f))
                            Box(
                                modifier = Modifier.padding(13.dp)
                            ) {

                                Button(
                                    onClick = {
                                        expanded = true
                                    }
                                ) {
                                    if (selectedIndex < seasons.size - 1 && selectedIndex > -1) {
                                        Text(
                                            seasons[selectedIndex].name,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = expanded,
                                        onDismissRequest = { expanded = false }
                                    ) {
                                        seasons.forEachIndexed { index, season ->
                                            DropdownMenuItem(onClick = {
                                                selectedIndex = index
                                                if (season.slug != null) {
                                                    onSeasonChange(season.slug!!)
                                                }
                                                expanded = false
                                            }) {
                                                Text(season.name)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
            }
        }
        var i: Long = 0;
        for (season in seasons) {
            Log.v("season", season.name)
            Log.v("selectedSeasonId", selectedSeasonId!!)
            Log.v("mode", mode)
            Log.v("seasonSlug", season.slug!!)
            if ("${season.slug}" == "$selectedSeasonId" || mode == "television") {
                Log.v("episodes", season.episodes.toString())
                if (mode == "television") {
                    Divider(color = Color(1f, 1f, 1f, 0.1f), thickness = 1.dp)
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(13.dp)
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
                        EpisodeRow(
                            navController,
                            episode,
                            id = episode.slug,
                            name = episode.name,
                            description = episode.description,
                            imageUrl = episode.imageUrl,
                            published = episode.published,
                            url = episode.url,
                            showUrl = url,
                            duration = episode.duration,
                            position = episode.position,
                            isExpanded = false
                        )
                    }
                    i += 1
                }
            }
        }
    }
}

