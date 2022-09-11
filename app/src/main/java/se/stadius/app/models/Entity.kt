package se.stadius.app.models

import java.util.Date
import androidx.compose.ui.graphics.Color
import se.stadius.app.utils.colorFromHTML

open class Entity : Node() {
    var colorScheme: ColorScheme? = null
    private var _uri : String? = null
    private var _url: String? = null
    var type : String = "node"
    var colorHex: String? = "#888888"
    var name : String = ""
    var description : String? = ""
    var mImageUrl : String? = null
    var imageUrl: String?
        get() : String? {
            if (mImageUrl == null) {
                if (this.images.isNotEmpty()) {
                    return this.images[0].url
                }
            }
            return mImageUrl
        }
        set(value) {
            mImageUrl = value
            if (value != null) {
                val image = Image()
                image.url = value
                image.id = value
                this.images.add(image)
            }
        }
    var images: MutableList<Image> = mutableListOf()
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
                return "stadius:${type}:${id}"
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
                return "https://open.alexfors.se/${type}/${id}"
            }
        }
        set(value) {
            _url = value
        }
    var published: Date? = null
    var isFavorite: Boolean = false
    var collection : Entity? = null
    var belongsTo: Entity? = null
    var creators : MutableList<Creator> = mutableListOf()
}