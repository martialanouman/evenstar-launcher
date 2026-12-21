package app.evenstar.launcher.adapter.persistence.room

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index

@Entity(
    tableName = "favorite",
    primaryKeys = ["package", "activity", "profile", "profile_id"],
    foreignKeys = [
        ForeignKey(
            entity = FavoriteProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profile_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("profile_id")]
)
data class FavoriteEntity(
    @Embedded val key: AppKeyColumns,
    @ColumnInfo(name = "profile_id") val profileId: Long,
    /** Epoch ms. */
    @ColumnInfo(name = "added_at") val addedAt: Long
)
