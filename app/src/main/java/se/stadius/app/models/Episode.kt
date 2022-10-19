package se.stadius.app.models

open class Episode : PlayableCreativeNode() {
    var persons : MutableList<Person> = mutableListOf()
    var transcript : Transcript? = null
    var season: Season?
        get() {
            return belongsToContext as Season?
        }
        set(value) {
            belongsToContext = value
        }
    var show: Show?
        get() {
            return belongsTo as Show?
        }
        set(value) {
            belongsTo = value
        }
}