package se.stadius.shared.models

open class Enclosure : Node() {
    var contentType : String = ""
    var consumable: ConsumableCreativeNode? = null
    var license: License? = null
    var book: Book? = null
    var body: String? = null
    val isPlayable : Boolean
        get() {
            return this.url.isNotEmpty()
        }
}