package se.stadius.app.models

import java.util.Date
import androidx.compose.ui.graphics.Color
import androidx.room.ColumnInfo
import se.stadius.app.utils.colorFromHTML

open class Node : BaseNode() {
    var colorScheme: ColorScheme? = null
    private var _uri : String? = null
    private var _url: String? = null
    var type : String = "node"
    var colorHex: String? = "#888888"
    var name : String = ""
    var description : String? = ""
    var imageUrl : String? = null
    var showId : String? = null
    val color : Color
        get() : Color {
            return colorFromHTML(colorHex)
        }
    var externalUrl : String? = null
    var uri : String?
        get() : String? {
            if (_uri != null) {
                return _uri;
            } else {
                return "stadius:${type}:${slug}"
            }
        }
        set(value) {
            _uri = value
        }
    var url : String?
        get() : String? {
            if (_url != null) {
                return _url;
            } else {
                return "https://open.skyloft.nu/${type}/${slug}"
            }
        }
        set(value) {
            _url = value
        }
    var published: Date? = null
    var isFavorite: Boolean = false
    var collection : Node? = null
    var _belongsTo: Node? = null
    open var belongsTo: Node?
        get(){
            return _belongsTo
        }
        set(value) {
            this._belongsTo = value
        }
}