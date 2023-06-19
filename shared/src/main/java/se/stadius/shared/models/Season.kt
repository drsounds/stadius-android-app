package se.stadius.shared.models

import androidx.compose.ui.graphics.Color
import se.stadius.shared.utils.colorFromHTML


class Season : CreativeSeries<Episode>() {
    var show: Show?
        get(){
            return belongsTo as Show?
        }
        set(value) {
            belongsTo = value
        }
    var episodes : MutableList<Episode>
        get() {
            return this.contents
        }
        set(value) {
            contents = value
        }
}