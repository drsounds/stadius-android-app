package se.stadius.app.features.search

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.createStadiusService
import se.stadius.app.models.Node

class SearchViewModel : ViewModel() {
    var q : MutableLiveData<String> = MutableLiveData("")
    var status : MutableLiveData<Int> = MutableLiveData(0)
    var nodes : MutableLiveData<List<Node>> = MutableLiveData(listOf())
    var types : MutableLiveData<List<String>> = MutableLiveData(listOf())
    var type : MutableLiveData<String?> = MutableLiveData(null)

    @DelicateCoroutinesApi
    fun loadSearch(q : String, typ: String? = null, context: Context) {

        this.type.value = typ
        this.q.value = q
        if (q.length < 2) {
            this.status.value = 0
            return
        }
        this.status.value = 100
        viewModelScope.launch {
            val result = createStadiusService(context).search(q, typ)
            GlobalScope.launch(Dispatchers.Main) {
                if (result != null) {
                    val objects = mutableListOf<Node>()
                    val objectTypes = mutableListOf<String>()
                    for (show in result.shows) {
                        if (!objectTypes.contains("show")) {
                            objectTypes.add("show")
                        }
                        objects.add(
                            Node(
                                uri="stadius:show:${show.id}",
                                name=show.name,
                                type="show",
                                id = show.id,
                                duration = 0,
                                description = show.description,
                                imageUrl = show.imageUrl,
                                position = 0,
                                number = 0,
                                episodeId = show.id,
                                parentId = null,
                                seasonId = null,
                                showId = null
                            )
                        )
                    }
                    for (episode in result.episodes) {
                        if (!objectTypes.contains("episode")) {
                            objectTypes.add("episode")
                        }
                        objects.add(
                            Node(
                                uri="stadius:episode:${episode.id}",
                                name=episode.name,
                                type="episode",
                                id = episode.id,
                                duration = 0,
                                description = episode.description,
                                imageUrl = episode.imageUrl,
                                position = 0,
                                number = 0,
                                episodeId = episode.id,
                                parentId = null,
                                seasonId = null,
                                showId = null
                            )
                        )
                    }
                    nodes.value = objects
                    types.value = objectTypes
                    status.value = 200
                } else {
                    status.value = 500
                }
            }
        }
    }
    fun setType(type: String?) {
        this.type.value = type
    }
}