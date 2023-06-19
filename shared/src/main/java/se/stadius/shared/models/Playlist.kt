package se.stadius.shared.models

class Playlist : CreativeNode() {
  var entries : MutableList<PlaylistEntry> = mutableListOf()
}