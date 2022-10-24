package se.stadius.app.models

open class Track : PlayableCreativeNode() {
    var release: Release?
        get() {
            return belongsTo as Release?
        }
        set(value) {
            belongsTo = value
        }
    var recording: Recording? = null
}