package se.stadius.app.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Publisher(
    @PrimaryKey val uuid: Int,
    val name : String?,
    @ColumnInfo(name = "url")
    val url : String?,
    @ColumnInfo(name = "email")
    val email : String?,
    @ColumnInfo(name = "termsOfUseUrl")
    val termsOfUseUrl: String?,
    @ColumnInfo(name = "privacyPolicyUrl")
    val privacyPolicyUrl: String?
)
