package se.stadius.app.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.palette.graphics.Palette

class PaletteViewModel : ViewModel() {
    var palettes : MutableLiveData<MutableMap<String, Palette?>> = MutableLiveData(mutableMapOf())
    val colors : MutableLiveData<MutableMap<String, Color>> = MutableLiveData(mutableMapOf())
    fun put(imageUrl: String, palette: Palette?) {
        palettes.value!![imageUrl] = palette
        if (palette != null) {
            colors.value!![imageUrl] = Color(palette.getVibrantColor(Color.Gray.value.toInt()))
        } else {
            colors.value!![imageUrl] = Color.Gray
        }
    }
    fun contains(imageUrl: String) : Boolean {
        return palettes.value!!.containsKey(imageUrl)
    }
    fun get(imageUrl: String): Palette? {
        return palettes.value!![imageUrl]
    }
    fun getColor(imageUrl: String, defaultColor: Color = Color.Gray) : Color {
        if (colors.value!!.containsKey(imageUrl)) {
            return colors.value!![imageUrl]!!
        }
        return defaultColor
    }
}