package se.stadius.app.models

/**
 * One row of a [Playlist]: a stored, portable content reference - a
 * `musik:` URI (RFC-0002) or legacy `spacify:` content ref, a `spacify:`
 * app deep link (se.stadius.app.deeplink), or a plain `http(s)` link - plus
 * [node], the entry it resolves to. A [PlaylistStadiusService] backed by
 * storage (rather than an API that already embeds the node) keeps only
 * [uri] on disk and fills [node] in on read, via
 * se.stadius.app.service.PlaylistEntryResolver. Storing the reference
 * rather than a vendor-bound copy of the content is what makes a playlist
 * portable: any service capable of the reference's scheme can supply it.
 */
class PlaylistEntry : ReferenceNode() {
    var uri: String = ""

    /**
     * The row's own stable id within its playlist (a Room rowId or a
     * Firestore document id, depending on the backing
     * [se.stadius.app.service.PlaylistStadiusService]) - distinct from both
     * [uri] (the content reference it points at) and the inherited
     * [id][se.stadius.app.models.BaseNode.id] (the resolved [node]'s own
     * id). Used to remove or reorder this specific row without disturbing
     * others that may share the same [uri].
     */
    var entryId: String = ""
}