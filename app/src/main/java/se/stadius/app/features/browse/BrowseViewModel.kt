package se.stadius.app.features.browse

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import se.stadius.app.service.StadiusServices
import se.stadius.app.models.Hub
import se.stadius.app.models.Node

class BrowseViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var status : MutableLiveData<Int> = MutableLiveData(100)
    var hub : MutableLiveData<Hub?> = MutableLiveData(null)
    var url by mutableStateOf("")
    var q by mutableStateOf("")

    /** Whether [hub] is one of the signed-in user's own hubs (see [loadOwnHub]), not a curated one. */
    var isEditable by mutableStateOf(false)
        private set

    @DelicateCoroutinesApi
    fun load(context: Context, uriString : String = "stadius:view:start", q : String = "") {

        if (uriString == url && q == this.q) {
            return
        }
        status.value = 100;

        url = uriString
        this.q = q
        isEditable = false
        val path = uriString.replaceFirst("stadius:view:", "").replace(":", "/")
        viewModelScope.launch(dispatcher) {
            val obj = StadiusServices.browse(context).getHub(path)
            GlobalScope.launch(Dispatchers.Main) {
                hub.value = obj
                status.value = 100
                if (hub.value != null) {
                    status.value = 200
                } else {
                    status.value = 500
                }
            }
        }
    }

    /** Loads a hub the user owns (see [se.stadius.app.service.StadiusServices.hub]), editable in place. */
    fun loadOwnHub(context: Context, id: String) {
        status.value = 100
        url = ""
        isEditable = true
        viewModelScope.launch(dispatcher) {
            val result = StadiusServices.hub(context).getHub(id)
            withContext(Dispatchers.Main) {
                hub.value = result
                status.value = if (result != null) 200 else 500
            }
        }
    }

    /** Renames the hub and/or changes its description, then reloads it. */
    fun updateHub(name: String, description: String, context: Context) {
        val id = hub.value?.id ?: return
        viewModelScope.launch(dispatcher) {
            StadiusServices.hub(context).updateHub(id, name, description)
            withContext(Dispatchers.Main) {
                loadOwnHub(context, id)
            }
        }
    }

    /** Deletes the hub, then calls [onDeleted] (on the main thread) so the caller can navigate away. */
    fun deleteHub(context: Context, onDeleted: () -> Unit) {
        val id = hub.value?.id ?: return
        viewModelScope.launch(dispatcher) {
            StadiusServices.hub(context).deleteHub(id)
            withContext(Dispatchers.Main) {
                onDeleted()
            }
        }
    }

    /** Adds [node] to the end of the hub, then reloads it. */
    fun addEntry(node: Node, context: Context) {
        val current = hub.value ?: return
        viewModelScope.launch(dispatcher) {
            StadiusServices.hub(context).addNodeToHub(node.uri, current.id, current.entries.size)
            withContext(Dispatchers.Main) {
                loadOwnHub(context, current.id)
            }
        }
    }

    /** Removes the row [entryId] (see [se.stadius.app.models.HubEntry.entryId]), then reloads the hub. */
    fun removeEntry(entryId: String, context: Context) {
        val id = hub.value?.id ?: return
        viewModelScope.launch(dispatcher) {
            StadiusServices.hub(context).removeEntryFromHub(id, entryId)
            withContext(Dispatchers.Main) {
                loadOwnHub(context, id)
            }
        }
    }
}