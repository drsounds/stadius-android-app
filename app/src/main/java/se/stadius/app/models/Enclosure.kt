package se.stadius.app.models

import androidx.room.ColumnInfo
import androidx.room.PrimaryKey
import androidx.room.Relation

data class Enclosure(
    @ColumnInfo(name = "name")
    val name : String?,
    @ColumnInfo(name = "contentType")
    val contentType : String?,
    @PrimaryKey
    @ColumnInfo(name = "url")
    val url: String?,
    @Relation(
        parentColumn = "uuid",
        entityColumn = "episodeId"
    )
    val episode: Episode?,
    val license: License?
)