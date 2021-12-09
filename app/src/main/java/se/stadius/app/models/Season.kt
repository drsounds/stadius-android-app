package se.stadius.app.models

import se.stadius.app.db

data class Season(
    val id: String,
    val name: String,
    val description: String,
    val imageUrl: String?,
    val number: Int,
    val show: Show,
    val url : String?,
    var color : String?,
    var uri : String?
) {
    val episodes: MutableList<Episode> = mutableListOf()
    fun saveToLibrary() : Node {
        val node = Node(
            name=this.name!!,
            description =this.description!!,
            type="episode",
            uri=this.uri!!,
            duration = 0,
            parentId = this.show.uri!!,
            seasonId = this.uri!!,
            showId = this.show.uri!!,
            imageUrl = this.imageUrl!!,
            position = 0,
            number = this.number,
            episodeId = this.uri
        )
        if (db != null) {
            db!!.nodes().insertAll(
                node
            )
            this.show.saveToLibrary()
        }
        return node
    }
}