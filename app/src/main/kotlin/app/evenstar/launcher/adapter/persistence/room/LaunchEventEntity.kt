package app.evenstar.launcher.adapter.persistence.room

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "launch_event",
    indices = [Index("package", "activity", "profile"), Index("at")]
)
data class LaunchEventEntity(
    @Embedded val key: AppKeyColumns,
    /** Epoch ms. */
    val at: Long,
    @PrimaryKey(autoGenerate = true) val id: Long = 0
)

data class LaunchCount(@Embedded val key: AppKeyColumns, val count: Int)
