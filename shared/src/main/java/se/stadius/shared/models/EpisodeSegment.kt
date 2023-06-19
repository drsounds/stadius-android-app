package se.stadius.shared.models

class EpisodeSegment : Segment() {
    var episode : Episode?
        get(){
            return this.creative as Episode?
        }
        set(value) {
            this.creative = value
        }
}