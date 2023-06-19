package se.stadius.shared.models

class Price : BaseNode() {
    var amount: Float = 0f
    var currency: String = "SDP"
    var type: String = "perpetual"
}
