package app.evenstar.launcher.adapter.persistence.room

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "favorite_profile")
data class FavoriteProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val name: String,
    /** Un bit par jour, lundi = bit 0. */
    val days: Int,
    @ColumnInfo(name = "start_minute") val startMinute: Int,
    @ColumnInfo(name = "end_minute") val endMinute: Int,
    val enabled: Boolean
)
