package se.stadius.app.models


class Show : Entity() {
    var publisher : Publisher? = null // URL to
    var isSaved: Boolean = false
    var isFollowing : Boolean = false
    var memberships : MutableList<Membership> = mutableListOf()
    var episodes : MutableList<Episode> = mutableListOf()
    var seasons : MutableList<Season> = mutableListOf()
    var persons: MutableList<Person> = mutableListOf()
    var tags: MutableList<Tag> = mutableListOf() 
}
