package se.stadius.app.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "nodes")
data class Node(
    @PrimaryKey
    @ColumnInfo(name  = "id")
    val id : String? = "",
    @ColumnInfo(name  = "uri")
    var uri : String? = "",
    @ColumnInfo(name = "type")
    var type : String? = "",
    @ColumnInfo(name = "name")
    var name : String? = "",
    @ColumnInfo(name = "description")
    var description : String?,
    @ColumnInfo(name = "imageUrl")
    var imageUrl : String? = "",
    /* @ColumnInfo(name = "pubDate")
     var pubDate : Date,
     @ColumnInfo(name = "added")
     var added: Date,*/
    @ColumnInfo(name = "number")
    var number: Int = 0,
    @ColumnInfo(name = "parentId")
    var parentId : String? = "",
    @ColumnInfo(name = "position")
    var position : Long = 0L,
    @ColumnInfo(name = "episodeId")
    var episodeId : String? = "",
    @ColumnInfo(name = "SeasonId")
    var seasonId : String? = "",
    @ColumnInfo(name = "showId")
    var showId : String? = "",
    @ColumnInfo(name = "duration")
    var duration : Long = 0
) {
    var collection : Node? = null
    var creators : MutableList<Node> = mutableListOf()

    }