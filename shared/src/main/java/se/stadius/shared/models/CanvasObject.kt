package se.stadius.shared.models

import androidx.compose.runtime.mutableStateOf

open class CanvasObject : Node() {
    var subType: String? = null
    var theme: String? = "light"
    var _canvasObjectType: String = "canvasObject"
    var node: Node? = null
    open var canvasObjectType: String
        get() {
            return _canvasObjectType
        }
        set(value) {
            _canvasObjectType = value
        }

    var _objects: MutableList<CanvasObject> = mutableListOf()
    open var objects: MutableList<CanvasObject>
        get() {
            return _objects
        }
        set(value) {
            _objects = value
        }
    var sponsor: Sponsor? = null
    var body: String? = null
}