package se.stadius.app.features.hub_sections

/**
 * The [se.stadius.app.models.CanvasObject.canvasObjectType] values
 * [se.stadius.app.ui.component.canvas.CanvasObjectView] knows how to render,
 * with a human label for the type picker - the single place a new type needs
 * to be registered for the section/block editor to offer it.
 */
object BlockTypes {
    val ALL: List<Pair<String, String>> = listOf(
        "blurb" to "Blurb",
        "card" to "Card",
        "carousel" to "Carousel",
        "plain" to "Plain text",
        "block" to "Block",
        "image" to "Image",
        "button" to "Button",
        "html5" to "HTML",
        "drawing" to "Drawing"
    )

    fun label(type: String): String = ALL.firstOrNull { it.first == type }?.second ?: type
}
