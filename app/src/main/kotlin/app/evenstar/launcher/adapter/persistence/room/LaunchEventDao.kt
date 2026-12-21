package app.evenstar.launcher.adapter.persistence.room

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LaunchEventDao {
    @Insert
    suspend fun insert(event: LaunchEventEntity)

    @Query(
        "SELECT package, activity, profile, COUNT(*) AS count FROM launch_event " +
            "WHERE at >= :since GROUP BY 1, 2, 3"
    )
    fun countsSince(since: Long): Flow<List<LaunchCount>>

    @Query(
        "SELECT package, activity, profile FROM launch_event " +
            "GROUP BY 1, 2, 3 ORDER BY MAX(at) DESC LIMIT :limit"
    )
    fun recent(limit: Int): Flow<List<AppKeyColumns>>

    @Query("DELETE FROM launch_event WHERE at < :before")
    suspend fun deleteBefore(before: Long)

    @Query("DELETE FROM launch_event WHERE package = :pkg")
    suspend fun deleteFor(pkg: String)
}
