package se.stadius.shared.models

class PlayableEnclosure : Enclosure() {
    var playable: PlayableCreativeNode?
        get() {
            return consumable as PlayableCreativeNode?
        }
        set(value) {
            this.consumable = value
        }
}