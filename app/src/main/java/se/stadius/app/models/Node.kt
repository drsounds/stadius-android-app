package se.stadius.app.models

import android.util.Log
import java.util.Date
import androidx.compose.ui.graphics.Color
import androidx.room.ColumnInfo
import se.stadius.app.utils.colorFromHTML

open class Node : BaseNode() {
    var creators: MutableList<Creator> = mutableListOf()
    var colorScheme: ColorScheme? = null
    private var _uri : String? = null
    private var _url: String? = null
    var type : String = "node"
    var colorHex: String? = "#888888"
    var name : String = ""
    var description : String? = ""
    var showId : String? = null
    var _imageUrl : String? = null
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
    var belongsTo: Node? = null
    var belongsToContext: Node? = null
    open var imageUrl : String?
        get() {
            if (_imageUrl != null) {
                return _imageUrl
            }
            if (belongsToContext != null) {
                if (belongsToContext!!.imageUrl != null) {
                    return belongsToContext!!.imageUrl
                }
            }
            if (belongsTo != null) {
                if (belongsTo!!.imageUrl != null) {
                    return belongsTo!!.imageUrl
                }
            }
            return null
        }
        set(value: String?) {
            _imageUrl = value
            if (value != null) {
                Log.v("imageUrl", value)
            } else {
                Log.v("imageUrl", "null")
            }
        }
}