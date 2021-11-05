package se.stadius.app.models

data class Show (
    val name: String?,
    val description : String?,
    val imageUrl : String?,
    val url : String?
) {
    val seasons : MutableList<Season> = mutableListOf()
}
