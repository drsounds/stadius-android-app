package se.stadius.app.models

open class CreativeUnit<T : CreativeNode> : CreativeNode() {
    var contents: MutableList<T> = mutableListOf()
}