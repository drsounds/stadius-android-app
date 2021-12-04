package se.stadius.app.models

import androidx.compose.ui.graphics.ImageBitmap
import androidx.room.*

@Entity
data class Show (
    @PrimaryKey val uuid: String,
    @ColumnInfo(name = "name")
    val name: String?,
    @ColumnInfo(name = "description")
    val description : String?,
    @ColumnInfo(name =  "imageUrl")
    val imageUrl : String?,
    @ColumnInfo(name = "url")
    val url : String?,
    @ColumnInfo(name = "color")
    var color : String?,
    @Ignore
    val image: ImageBitmap?,

    @ColumnInfo(name = "membershipUrl")
    val membershipUrl : String?,
    @ColumnInfo(name = "tokenUrl")
    val tokenUrl : String?,
    val publisher : Publisher?, // URL to
    @ColumnInfo(name = "privacyPolicyUrl")
    val privacyPolicyUrl: String?, // URL to privacy policy page
    @ColumnInfo(name = "termsOfUseUrl")
    val termsOfUseUrl: String?, // URL to the publisher's terms of use
    @ColumnInfo(name = "uri")
    val uri : String?

) {
    @Relation(
        parentColumn = "uuid",
        entityColumn = "membershipId"
    )
    val memberships : MutableList<Membership> = mutableListOf()
    @Relation(
        parentColumn = "uuid",
        entityColumn = "episodeId"
    )
    val episodes : MutableList<Episode> = mutableListOf()
    @Relation(
        parentColumn = "uuid",
        entityColumn = "seasonId"
    )
    val seasons : MutableList<Season> = mutableListOf()
    @Relation(
        parentColumn = "uuid",
        entityColumn = "personId"
    )
    val persons: MutableList<Person> = mutableListOf()
}
