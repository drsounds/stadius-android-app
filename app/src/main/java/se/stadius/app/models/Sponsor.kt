package se.stadius.app.models

class Sponsor : Entity() {
    var product: Product? = null
    var price: Price? = null
    var company: Company? = null
}
