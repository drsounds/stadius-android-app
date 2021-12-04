package se.stadius.app.models

import androidx.room.ColumnInfo
import androidx.room.PrimaryKey

data class PlayerState(
    @PrimaryKey val uuid: Int,
    @ColumnInfo(name = "episodeId") val episodeId : String
)
