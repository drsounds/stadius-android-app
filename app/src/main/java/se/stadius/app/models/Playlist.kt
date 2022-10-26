package se.stadius.app.models

class Playlist : CreativeNode() {
  var entries : MutableList<PlaylistEntry> = mutableListOf()
}