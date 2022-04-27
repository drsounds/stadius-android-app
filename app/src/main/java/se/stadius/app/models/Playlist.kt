package se.stadius.app.models

class Playlist : Node() {
  var items : MutableList<PlaylistEntry> = mutableListOf()
}