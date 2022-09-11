package se.stadius.app.features.categories

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import se.stadius.app.models.Category

class CategoriesViewModel : ViewModel() {
    var categories : MutableLiveData<MutableList<Category>> = MutableLiveData(mutableListOf())
    fun loadCategoriesInCategory(categoryId: String) {

    }

}