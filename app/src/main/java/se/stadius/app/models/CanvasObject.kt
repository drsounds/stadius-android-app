package se.stadius.app.models

import androidx.compose.runtime.mutableStateOf

data class CanvasObject(
    var color : String?,
    var name : String?,
    var type : String?,
    var description: String?,
    var colorScheme: ColorScheme?,
    var subType: String?,
    var theme : String? = "light",
    var imageUrl: String?,
    var uri: String?,
    var objects : MutableList<CanvasObject> = mutableListOf(),
    var sponsor : Sponsor?
)
