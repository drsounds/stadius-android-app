package se.stadius.shared.models

class Sponsor : Node() {
    var product: Product? = null
    var price: Price? = null
    var company: Company? = null
}
