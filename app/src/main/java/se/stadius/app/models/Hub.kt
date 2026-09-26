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

  /**
   * A user-owned hub's own page layout: an ordered list of sections, each a
   * [CanvasObject] of whatever [CanvasObject.canvasObjectType] the user picked
   * (blurb, card, carousel, image, button...) - the same vocabulary
   * [se.stadius.app.ui.component.canvas.CanvasObjectView] already renders for
   * curated hubs. A section may itself hold child blocks one level deep, in
   * its own [CanvasObject.objects]. Edited and saved as a whole tree via
   * [se.stadius.app.service.BrowseStadiusService.updateHubSections] rather
   * than a create/update/delete call per node. Kept separate from [hubs]/
   * [objects] (curated sub-hubs) and [entries] (flat portable references) for
   * the same reason those two are kept apart from each other.
   */
  var sections: MutableList<CanvasObject> = mutableListOf()
}