package se.stadius.app.models

data class StoryletObject(
    val name: String?,
    val description: String?,
    val type: String?,
    val color : String?,
    val theme : String? = "dark",
    val url: String?,
    val imageUrl: String?,
    val canvasObject: CanvasObject?,
    val colorScheme: ColorScheme?
) {
}