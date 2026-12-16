package se.stadius.app.models

import android.util.Log
import java.util.Date
import androidx.compose.ui.graphics.Color
import se.stadius.app.utils.colorFromHTML

open class Node : BaseNode() {
    var creators: MutableList<Creator> = mutableListOf()
    var colorScheme: ColorScheme? = null
    private var _uri : String? = null
    private var _url: String? = null
    var _type : String = "_node"
    open var type : String
        get() {
            return _type
        }
        set(value) {
            _type = value
        }
    var colorHex: String = "#888888"
    var name : String = ""
    var description : String = ""
    var _isVideo : Boolean = false
    var _headerImageUrl : String? = null
    open var headerImageUrl : String?
        get() {
            return _headerImageUrl
        }
        set (value) {
            _headerImageUrl =value
        }
    open var isVideo: Boolean
        get() {
            return _isVideo
        }
        set(value) {
            _isVideo = value
        }
    var showId : String? = null
    var _imageUrl : String? = null
    val color : Color
        get() : Color {
            return colorFromHTML(colorHex)
        }
    var externalUrl : String? = null
    var uri : String
        get() : String {
            if (_uri != null) {
                return _uri!!;
            } else {
                return "stadius:${type}:${slug}"
            }
        }
        set(value) {
            _uri = value
        }
    var url : String
        get() : String {
            if (_url != null) {
                return _url!!;
            } else {
                return "https://open.skyloft.nu/${type}/${slug}"
            }
            ""
        }
        set(value) {
            _url = value
        }
    var published: Date? = null
    /** The service's own URI of this node when the signed-in user may edit it (Space Play's spacify:<type>:<id>), else null. */
    var editUri: String? = null
    var isFavorite: Boolean = false
    var collection : Node? = null
    var belongsTo: Node? = null
    var belongsToContext: Node? = null
    open var imageUrl : String
        get() {
            if (_imageUrl != null && _imageUrl != "") {
                return _imageUrl!!
            }
            if (belongsToContext != null) {
                if (belongsToContext!!.imageUrl != "") {
                    return belongsToContext!!.imageUrl
                }
            }
            if (belongsTo != null) {
                if (belongsTo!!.imageUrl != "") {
                    return belongsTo!!.imageUrl
                }
            }
            return "https://via.placeholder.com/1280/000000/FFFFFF/?text=Image Missing"
        }
        set(value: String) {
            _imageUrl = value
            Log.v("imageUrl", "null")
        }
    fun toNode() : Node {
        var node = Node()
        node.name = name
        node.description = description
        node.colorHex = colorHex
        node.type = type
        node.id = id
        node.slug = slug
        node.uri = uri
        node._imageUrl = _imageUrl
        return node
    }
}