package se.stadius.app.models

class Price : BaseNode() {
    var amount: Float = 0f
    var currency: String = "SDP"
    var type: String = "perpetual"
}
