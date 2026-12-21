package se.stadius.app.features.theme

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.preference.PreferenceManager
import se.stadius.app.MainActivity
import se.stadius.app.models.ColorScheme
import se.stadius.app.ui.theme.AppFont

class ThemeViewModel : ViewModel() {
    var colorScheme : MutableLiveData<ColorScheme?> = MutableLiveData(null)
    var isDynamicColors : MutableLiveData<Boolean> = MutableLiveData(true)
    var lightOrDarkMode : MutableLiveData<String> = MutableLiveData("auto")
    // Null means "no tint" - unlike accent_color this has no default value,
    // so an empty/unset preference should leave the background untouched
    // rather than fall back to some baked-in color.
    var backgroundTintColor : MutableLiveData<String?> = MutableLiveData(null)
    // Episode and show pages: fade the header image out towards the bottom,
    // and tint the page background with a gradient from the image colors.
    var fadeHeaderImage : MutableLiveData<Boolean> = MutableLiveData(false)
    var imageBackgroundTint : MutableLiveData<Boolean> = MutableLiveData(true)
    // Parallax scroll on the header image, fading and shrinking it on scroll.
    var headerImageParallax : MutableLiveData<Boolean> = MutableLiveData(false)
    // The app font: Nunito by default, Bungalow Sans as the previous one.
    var appFont : MutableLiveData<AppFont> = MutableLiveData(AppFont.DEFAULT)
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
        this.backgroundTintColor.value = sharedPreferences.getString("background_tint_color", null)
        this.isDynamicColors.value = sharedPreferences.getBoolean("use_material_you", false)
        this.lightOrDarkMode.value = sharedPreferences.getString("theme", "auto")
        this.fadeHeaderImage.value = sharedPreferences.getBoolean("fade_header_image", false)
        this.imageBackgroundTint.value = sharedPreferences.getBoolean("image_background_tint", true)
        this.headerImageParallax.value = sharedPreferences.getBoolean("header_image_parallax", false)
        this.appFont.value = AppFont.fromKey(sharedPreferences.getString("font", AppFont.DEFAULT.key))
        val appCompatActivity = (context as Activity)
        val nightMode = when (appCompatActivity.resources?.configuration?.uiMode?.and(Configuration.UI_MODE_NIGHT_MASK)) {
            Configuration.UI_MODE_NIGHT_YES -> true
            Configuration.UI_MODE_NIGHT_NO -> false
            Configuration.UI_MODE_NIGHT_UNDEFINED -> false
            else -> false
        }
        val window = appCompatActivity.window
        val theme = sharedPreferences.getString("theme", "auto")
        when (theme) {
            "night" -> {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
                window.navigationBarColor = Color.parseColor("#000000")
                window.statusBarColor = Color.parseColor("#000000")
            }
            "day" -> {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                window.decorView.systemUiVisibility = 0
                window.navigationBarColor = Color.parseColor("#ffffff")
                window.statusBarColor = Color.parseColor("#ffffff")
            }
            else -> {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
                if (nightMode) {
                    window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
                    window.navigationBarColor = Color.parseColor("#000000")
                    window.statusBarColor = Color.parseColor("#000000")
                } else {
                    window.decorView.systemUiVisibility = 0
                    window.navigationBarColor = Color.parseColor("#000000")
                    window.statusBarColor = Color.parseColor("#ffffff")
                }
            }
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