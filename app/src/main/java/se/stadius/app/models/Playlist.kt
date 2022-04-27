package se.stadius.app.models

data class Playlist (
    var id: String = "",
    var name: String = "",
    var uri: String = "",
) {
    var items: MutableList<PlaylistEntry> = mutableListOf()
}