package se.stadius.app.features.theme

import android.content.Context
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.preference.PreferenceManager
import se.stadius.app.models.ColorScheme
import se.stadius.app.utils.colorFromHTML

class ThemeViewModel : ViewModel() {
    var colorScheme : MutableLiveData<ColorScheme?> = MutableLiveData(null)
    var isDynamicColors : MutableLiveData<Boolean> = MutableLiveData(true)
    var lightOrDarkMode : MutableLiveData<String> = MutableLiveData("auto")
    fun setColorScheme(colorScheme: ColorScheme) {
        this.colorScheme.value = colorScheme
    }
    fun loadTheme(context: Context) {
        val sharedPreferences =
            PreferenceManager.getDefaultSharedPreferences(context)
        val primary = sharedPreferences.getString("accent_color", "#0088ff")
        Log.v("primary", primary!!)
        val colorScheme = ColorScheme()
        colorScheme.tertiary = primary
        this.colorScheme.value = colorScheme
        this.isDynamicColors.value = sharedPreferences.getBoolean("use_material_you", false)
        this.lightOrDarkMode.value = sharedPreferences.getString("theme", "auto")
        when (this.lightOrDarkMode.value!!) {
            "night" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            "day" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            else -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }
    init {
        val colorScheme = ColorScheme()
        colorScheme.apply {
            primary = "#ff0000"
            secondary = "#b6d0e0"
            tertiary = "#b2d6b0"
        }
        this.setColorScheme(
            colorScheme = colorScheme
        )
    }
}