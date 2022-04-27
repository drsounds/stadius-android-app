package se.stadius.app.models

import androidx.room.ColumnInfo
import androidx.room.PrimaryKey

open class BaseNode {
    @PrimaryKey
    @ColumnInfo(name  = "id")
    var id: String = ""
}