package se.stadius.app.models

import androidx.compose.ui.graphics.Color
import se.stadius.app.utils.colorFromHTML

open class Hub : CanvasObject() {
  var parent: Hub? = null
  var hubType: String?
    get() {
      return subType
    }
    set(value) {
      subType = value
    }
  var hubs: MutableList<Hub>
    get() {
      return objects as MutableList<Hub>
    }
    set(value) {
      objects = value as MutableList<CanvasObject>
    }

  /**
   * A user-owned hub's rows (see [se.stadius.app.service.BrowseStadiusService]'s
   * CRUD methods): a portable content reference per row, resolved to a
   * [Node][se.stadius.app.models.Node] on read - the same shape as
   * [Playlist.entries]. Kept separate from [hubs]/[objects], which hold
   * curated, service-built sub-hubs rather than a user's own rows.
   */
  var entries: MutableList<HubEntry> = mutableListOf()
}