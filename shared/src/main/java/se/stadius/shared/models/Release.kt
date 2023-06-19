package se.stadius.shared.models

open class Release : CreativeUnit<Track>() {
    var isPlayable : Boolean = false
    var tracks : MutableList<Track>
        get() {
            return contents
        }
        set(value) {
            contents = value
        }
}