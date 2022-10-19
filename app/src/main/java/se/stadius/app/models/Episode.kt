package se.stadius.app.models

open class Episode : PlayableCreativeNode() {
    var persons : MutableList<Person> = mutableListOf()
    var transcript : Transcript? = null
    var season: Season?
        get() {
            return belongsTo as Season?
        }
        set(value) {
            belongsToContext = value
        }
    var show: Show?
        get() {
            return belongsToContext as Show?
        }
        set(value) {
            belongsToContext = value
        }
}