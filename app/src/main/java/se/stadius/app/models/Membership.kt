package se.stadius.app.models

data class Membership(
    val name : String = "free",
    val description : String = "",
    val price : Float = 0f,
    val currency : String = "SDP",
    val type : String = "monthly",
    val url : String = ""
)
