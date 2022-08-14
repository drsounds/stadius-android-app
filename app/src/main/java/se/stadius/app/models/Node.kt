package se.stadius.app.models

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import se.stadius.app.utils.colorFromHTML

@Entity(tableName = "nodes")
open class Node : BaseNode() {
    var colorScheme: ColorScheme? = null
    @ColumnInfo(name  = "uri")
    private var _uri : String? = null
    @ColumnInfo(name = "type")
    var type : String = ""
    var colorHex: String = "#888888"
    @ColumnInfo(name = "name")
    var name : String = ""
    @ColumnInfo(name = "description")
    var description : String = ""
    @ColumnInfo(name = "imageUrl")
    var imageUrl : String? = null
    @ColumnInfo(name = "number")
    var number: Int = 0
    @ColumnInfo(name = "position")
    var position : Long = 0L
    var showId : String? = null
    @ColumnInfo(name = "duration")
    var duration : Long = 0
    val color : Color
        get() : Color {
            return colorFromHTML(colorHex)
        }
    var url : String? = null
    var externalUrl : String? = null
    var uri : String?
        get() : String? {
            if (_uri != null) {
                return _uri;
            } else {
                return "stadius:${type}:${id}"
            }
        }
        set(value) {
            _uri = value
        }
    var creators : MutableList<Creator> = mutableListOf()
    var collection : Node? = null
}