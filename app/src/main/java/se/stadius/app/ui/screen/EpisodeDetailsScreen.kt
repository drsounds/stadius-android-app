package se.stadius.app.ui.screen

import android.content.Context
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import se.stadius.app.service.RSSFeedService
import se.stadius.app.ui.EpisodeDetailsView
import java.util.*

@ExperimentalCoilApi
@ExperimentalAnimationApi
@Composable
fun EpisodeDetailsScreen(
    navController: NavController,
    model : EpisodeDetailsViewModel = viewModel(),
    playerViewModel: PlayerViewModel = viewModel()
) {
    val color by model.color.observeAsState()
    val episode by model.episode.observeAsState()
    val show by model.show.observeAsState()
    val status by model.status.observeAsState()
    val selectedSeasonId by model.selectedSeasonId.observeAsState()
    val context = LocalContext.current
    if (status == 200) {
        if (episode != null && show != null) {
            EpisodeDetailsView(
                navController,
                show = show!!,
                episode = episode!!,
                color = color!!,
                selectedSeasonId = selectedSeasonId!!,
                onSeasonIdSelected = { seasonId: String ->
                    model.selectedSeasonId.value = seasonId
                },
                onPlayButtonClicked = { e ->
                    if (e.enclosures.count() > 0) {
                        val enclosure = e.enclosures[0]
                        val enclosureUrl = enclosure!!.url!!
                        val contentType = enclosure!!.contentType!!

                        when {
                            contentType.startsWith("audio/") -> {
                                playerViewModel.playTrack(enclosure, context)
                                navController.navigate("player")
                            }
                            enclosureUrl.endsWith(".json") -> {
                                navController.navigate(
                                    "storylet/" + Base64.getEncoder()
                                        .encodeToString(enclosureUrl.toByteArray())
                                )

                            }
                            else -> {
                                navController.navigate(
                                    "enclosure/" + Base64.getEncoder()
                                        .encodeToString(enclosureUrl.toByteArray())
                                )
                            }
                        }
                    }
                }
            )
        } else {
            Box(modifier= Modifier.fillMaxSize(1f)) {
                Text("Error")
            }
        }
    } else {
        Box(modifier= Modifier.fillMaxSize(1f)) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}

class EpisodeDetailsViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var show : MutableLiveData<Show?> = MutableLiveData(null)
    var episode : MutableLiveData<Episode?> = MutableLiveData(null)
    var season : MutableLiveData<Season?> = MutableLiveData(null)
    var showUrl by mutableStateOf("")
    var status : MutableLiveData<Int> = MutableLiveData(100)
    var episodeId by mutableStateOf<String>("")
    var color : MutableLiveData<Color> = MutableLiveData<Color>(Color.Transparent)
    var selectedSeasonId : MutableLiveData<String?> = MutableLiveData("")
    fun loadEpisode(showUrl: String, id: String, context: Context) {
        if (this.showUrl == showUrl && this.episodeId == id) return;
        this.showUrl = showUrl
        this.episodeId = id
        viewModelScope.launch(dispatcher) {
            var showService = RSSFeedService()

            show.value = showService.loadPodcast(showUrl, context)
            if (show.value != null) {
                for (_season in show.value!!.seasons) {
                    for (_episode in _season.episodes) {
                        if (_episode.id == id) {
                            episode.value = _episode
                            season.value = _season
                            GlobalScope.launch(Dispatchers.Main) {
                                selectedSeasonId.value = season.value!!.id
                            }
                            status.value = 200
                        }
                    }
                }
            }
        }
    }
}