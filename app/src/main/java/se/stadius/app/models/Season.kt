package se.stadius.app.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Relation

@Entity
data class Season(
    val id: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "description")
    val description: String,
    @ColumnInfo(name = "imageUrl")
    val imageUrl: String?,
    @ColumnInfo(name = "number")
    val number: Int,
    @ColumnInfo(name = "show")
    val show: Show,
    @ColumnInfo(name = "url")
    val url : String?,
    @ColumnInfo(name = "color")
    var color : String?,
    @ColumnInfo(name = "uri")
    var uri : String?
) {
    @Relation(
        parentColumn = "id",
        entityColumn = "episodeId"
    )
    val episodes: MutableList<Episode> = mutableListOf()
}