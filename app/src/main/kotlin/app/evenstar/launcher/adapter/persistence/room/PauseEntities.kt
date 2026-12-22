package app.evenstar.launcher.adapter.persistence.room

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import app.evenstar.domain.pause.PauseOutcome

@Entity(tableName = "pause_rule", primaryKeys = ["package", "activity", "profile"])
data class PauseRuleEntity(@Embedded val key: AppKeyColumns, val active: Boolean)

@Entity(tableName = "pause_event", indices = [Index("at")])
data class PauseEventEntity(
    @Embedded val key: AppKeyColumns,
    /** Epoch ms. */
    val at: Long,
    val outcome: PauseOutcome,
    val intention: String?,
    @ColumnInfo(name = "duration_minutes") val durationMinutes: Int?,
    @PrimaryKey(autoGenerate = true) val id: Long = 0
)
