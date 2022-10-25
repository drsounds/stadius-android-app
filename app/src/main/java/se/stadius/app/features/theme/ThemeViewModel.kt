package se.stadius.app.features.theme

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import se.stadius.app.models.ColorScheme

class ThemeViewModel : ViewModel() {
    var colorScheme : MutableLiveData<ColorScheme?> = MutableLiveData(null)
    var isDynamicColors : MutableLiveData<Boolean> = MutableLiveData(false)
    var lightOrDarkMode : MutableLiveData<String> = MutableLiveData("auto")
    fun setColorScheme(colorScheme: ColorScheme) {
        this.colorScheme.value = colorScheme
    }
    fun loadTheme() {

    }
    init {
        val colorScheme = ColorScheme()
        colorScheme.apply {
            primary = "#e6ceae"
            secondary = "#b6d0e0"
            tertiary = "#b2d6b0"
        }
        this.setColorScheme(
            colorScheme = colorScheme
        )
    }
}