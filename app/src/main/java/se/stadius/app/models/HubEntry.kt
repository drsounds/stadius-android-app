package se.stadius.app.models

/**
 * One row of a user-owned [Hub]: a stored, portable content reference,
 * resolved back to [node] on read via
 * [se.stadius.app.service.PlaylistEntryResolver] - the same reference/resolve
 * split [PlaylistEntry] uses, so a hub (like a playlist) stores only a
 * `musik:`/`spacify:`/`http(s)` reference rather than a vendor-bound copy of
 * the content.
 */
class HubEntry : ReferenceNode() {
    var uri: String = ""

    /**
     * The row's own stable id within its hub (a Firestore document id,
     * depending on the backing [se.stadius.app.service.BrowseStadiusService])
     * - distinct from both [uri] and the inherited
     * [id][se.stadius.app.models.BaseNode.id] of the resolved [node]. Used to
     * remove this specific row without disturbing others that may share the
     * same [uri].
     */
    var entryId: String = ""
}
