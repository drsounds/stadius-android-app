package se.stadius.shared.models

open class CreativeUnit<T : CreativeNode> : CreativeNode() {
    var contents: MutableList<T> = mutableListOf()
}