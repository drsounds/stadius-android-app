package se.stadius.app.features.theme

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import se.stadius.app.models.ColorScheme

class ThemeViewModel : ViewModel() {
    var colorScheme : MutableLiveData<ColorScheme?> = MutableLiveData(null)

    fun setColorScheme(colorScheme: ColorScheme) {
        this.colorScheme.value = colorScheme
    }
    init {
        this.setColorScheme(
            ColorScheme(
            "#e6ceae",
                "#b6d0e0",
                "#b2d6b0"
            )
        )
    }
}