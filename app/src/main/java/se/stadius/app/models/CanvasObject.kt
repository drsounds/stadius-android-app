package se.stadius.app.models

import androidx.compose.runtime.mutableStateOf

open class CanvasObject : Node() {
    var subType: String? = null
    var theme: String? = "light"
    var objects: MutableList<CanvasObject> = mutableListOf()
    var sponsor: Sponsor? = null
    var body: String? = null
}