package se.stadius.app.models

import androidx.compose.runtime.mutableStateOf

data class CanvasObject(
    var color : String?,
    var name : String?,
    var type : String?,
    var description: String?,
    var colorScheme: ColorScheme?,
    var objects : MutableList<CanvasObject> = mutableListOf()
)
