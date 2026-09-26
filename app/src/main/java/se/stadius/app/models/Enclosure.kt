package se.stadius.app.models

open class Enclosure : Node() {
    var contentType : String = ""
    var consumable: ConsumableCreativeNode? = null
    var license: License? = null
    var book: Book? = null
    var body: String? = null
    /** Extra HTTP headers (e.g. an OAuth Authorization header) [AudioPlayerService] must send when fetching [url]. */
    var httpHeaders: Map<String, String> = emptyMap()
    val isPlayable : Boolean
        get() {
            return this.url.isNotEmpty()
        }
}