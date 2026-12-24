package app.evenstar.launcher.adapter.persistence.room

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PauseDao {
    @Query("SELECT * FROM pause_rule")
    fun rules(): Flow<List<PauseRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setRule(rule: PauseRuleEntity)

    @Query("DELETE FROM pause_rule WHERE package = :pkg")
    suspend fun deleteRules(pkg: String)

    @Query("DELETE FROM pause_rule")
    suspend fun deleteAllRules()

    @Insert
    suspend fun insertEvent(event: PauseEventEntity)

    @Query("SELECT * FROM pause_event WHERE at >= :since ORDER BY at")
    fun eventsSince(since: Long): Flow<List<PauseEventEntity>>

    @Query("DELETE FROM pause_event WHERE package = :pkg")
    suspend fun deleteEvents(pkg: String)
}
