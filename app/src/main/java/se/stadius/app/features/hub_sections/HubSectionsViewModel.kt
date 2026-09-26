package se.stadius.app.features.hub_sections

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import se.stadius.app.models.CanvasObject
import se.stadius.app.service.StadiusServices
import java.util.UUID

/**
 * Backs [HubSectionsScreen]: a hub's own page layout (see
 * [se.stadius.app.models.Hub.sections]) - an ordered list of sections, each
 * optionally holding blocks one level deep. Every add/edit/delete/reorder
 * mutates the in-memory tree, then saves it whole via
 * [se.stadius.app.service.BrowseStadiusService.updateHubSections] rather than
 * a network call per node.
 */
class HubSectionsViewModel : ViewModel() {
    var status: MutableLiveData<Int> = MutableLiveData(0)
    var sections: MutableLiveData<MutableList<CanvasObject>> = MutableLiveData(mutableListOf())

    private var hubId: String = ""

    fun load(context: Context, id: String) {
        hubId = id
        status.value = 100
        viewModelScope.launch(Dispatchers.IO) {
            val hub = StadiusServices.hub(context).getHub(id)
            withContext(Dispatchers.Main) {
                sections.value = hub?.sections ?: mutableListOf()
                status.value = if (hub != null) 200 else 500
            }
        }
    }

    private fun persist(context: Context) {
        val current = sections.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            StadiusServices.hub(context).updateHubSections(hubId, current)
        }
    }

    /** Notifies observers that the (already-mutated in place) list changed, then saves it. */
    private fun commit(list: MutableList<CanvasObject>, context: Context) {
        sections.value = list
        persist(context)
    }

    fun addSection(type: String, result: BlockFormResult, context: Context) {
        val list = sections.value ?: mutableListOf()
        list.add(newBlock(type, result))
        commit(list, context)
    }

    fun updateSection(sectionId: String, result: BlockFormResult, context: Context) {
        val list = sections.value ?: return
        list.find { it.id == sectionId }?.applyForm(result)
        commit(list, context)
    }

    fun deleteSection(sectionId: String, context: Context) {
        val list = sections.value ?: return
        list.removeAll { it.id == sectionId }
        commit(list, context)
    }

    fun moveSection(sectionId: String, delta: Int, context: Context) {
        val list = sections.value ?: return
        moveWithin(list, sectionId, delta)
        commit(list, context)
    }

    fun addBlock(sectionId: String, type: String, result: BlockFormResult, context: Context) {
        val list = sections.value ?: return
        list.find { it.id == sectionId }?.objects?.add(newBlock(type, result))
        commit(list, context)
    }

    fun updateBlock(sectionId: String, blockId: String, result: BlockFormResult, context: Context) {
        val list = sections.value ?: return
        list.find { it.id == sectionId }?.objects?.find { it.id == blockId }?.applyForm(result)
        commit(list, context)
    }

    fun deleteBlock(sectionId: String, blockId: String, context: Context) {
        val list = sections.value ?: return
        list.find { it.id == sectionId }?.objects?.removeAll { it.id == blockId }
        commit(list, context)
    }

    fun moveBlock(sectionId: String, blockId: String, delta: Int, context: Context) {
        val list = sections.value ?: return
        list.find { it.id == sectionId }?.objects?.let { moveWithin(it, blockId, delta) }
        commit(list, context)
    }

    private fun newBlock(type: String, result: BlockFormResult): CanvasObject = CanvasObject().apply {
        id = UUID.randomUUID().toString()
        canvasObjectType = type
        applyForm(result)
    }

    private fun CanvasObject.applyForm(result: BlockFormResult) {
        name = result.name
        description = result.description
        imageUrl = result.imageUrl
        body = result.body
        uri = result.uri
    }

    private fun moveWithin(list: MutableList<CanvasObject>, id: String, delta: Int) {
        val index = list.indexOfFirst { it.id == id }
        if (index == -1) return
        val newIndex = (index + delta).coerceIn(0, list.size - 1)
        if (newIndex == index) return
        list.add(newIndex, list.removeAt(index))
    }
}
