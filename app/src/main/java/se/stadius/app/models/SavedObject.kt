package se.stadius.app.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "savedObjects")
data class SavedObject(
    @ColumnInfo(name = "contentUrl")
    var contentUrl : String,
    @PrimaryKey
    @ColumnInfo(name  = "uri")
    var uri : String,
    @ColumnInfo(name = "type")
    var type : String,
    @ColumnInfo(name = "name")
    var name : String,
    @ColumnInfo(name = "description")
    var description : String,
    @ColumnInfo(name = "imageUrl")
    var imageUrl : String,
    @ColumnInfo(name = "pubDate")
    var pubDate : Date,
    @ColumnInfo(name = "added")
    var added: Date,
    @ColumnInfo(name = "number")
    var number: Int = 0,
    @ColumnInfo(name = "parentId")
    var parentId : String = "",
    @ColumnInfo(name = "position")
    var position : Long = 0,
    @ColumnInfo(name = "duration")
    var duration : Long = 0,
    @ColumnInfo(name = "isFavorite")
    var isFavorite : Boolean = false,
    @ColumnInfo(name = "isPlayLater")
    var isPlayLater : Boolean = false
)
