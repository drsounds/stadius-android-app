package se.stadius.app.models

class EpisodeSegment : Segment<Episode>() {
    var episode : Episode?
        get(){
            return this.creative
        }
        set(value) {
            this.creative = value
        }
}