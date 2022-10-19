package se.stadius.app.models

open class Release : CreativeUnit<Track>() {
    var tracks : MutableList<Track>
        get() {
            return contents
        }
        set(value) {
            contents = value
        }
}