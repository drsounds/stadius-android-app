package se.stadius.app.models

data class Price(
    var amount : Float = 0f,
    var currency : String = "SDP",
    var type : String = "perpetual"
)
