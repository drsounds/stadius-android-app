package se.stadius.app.features.category

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.service.StadiusServices
import se.stadius.app.features.node.NodeDetailsViewModel
import se.stadius.app.models.Category

class CategoryDetailsViewModel : NodeDetailsViewModel<Category>() {
    var category : MutableLiveData<Category>
        get() {
            return node
        }
        set(value) {
            node = value
        }

    fun loadCategory(id: String, context: Context) {
        status.value = 100
        viewModelScope.launch {
            val categoryResult = StadiusServices.browse(context).getCategory(id)
            GlobalScope.launch(Dispatchers.Main) {
                if (categoryResult != null) {
                    category.value = categoryResult
                    status.value = 200
                } else {
                    Toast.makeText(context, "Could not load category", Toast.LENGTH_LONG).show()
                    status.value = 500
                }

            }
        }
    }
}