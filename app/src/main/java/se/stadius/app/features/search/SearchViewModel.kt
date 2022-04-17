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
        viewModelScope.launch {
            val result = createStadiusService(context).search(q, typ)
            GlobalScope.launch(Dispatchers.Main) {
                if (result != null) {
                    val objects = mutableListOf<Node>()
                    val objectTypes = mutableListOf<String>()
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