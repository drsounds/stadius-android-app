package se.stadius.app.features.publisher

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.createStadiusService
import se.stadius.app.features.node.NodeDetailsViewModel
import se.stadius.app.models.Publisher

class PublisherDetailsViewModel : NodeDetailsViewModel<Publisher>() {
    var publisher : MutableLiveData<Publisher>
        get() {
            return node as MutableLiveData<Publisher>
        }
        set(value) {
            node = value
        }

    fun loadPublisher(id: String, context: Context) {
        status.value = 100
        viewModelScope.launch {
            val publisherResult = createStadiusService(context).getPublisher(id)
            GlobalScope.launch(Dispatchers.Main) {
                if (publisherResult != null) {
                    publisher.value = publisherResult
                    status.value = 200
                } else {
                    Toast.makeText(context, "Could not load publisher", Toast.LENGTH_LONG).show()
                    status.value = 500
                }

            }
        }
    }
}