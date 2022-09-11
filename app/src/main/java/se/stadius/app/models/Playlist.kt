package se.stadius.app.models

class Playlist : Entity() {
  var items : MutableList<PlaylistEntry> = mutableListOf()
}