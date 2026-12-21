package app.evenstar.launcher.adapter.persistence.room

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorite WHERE profile_id = :profileId ORDER BY added_at")
    fun favorites(profileId: Long): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(favorite: FavoriteEntity)

    /** Par clé primaire : `added_at` est ignoré. */
    @Delete
    suspend fun delete(favorite: FavoriteEntity)

    @Query("DELETE FROM favorite WHERE package = :pkg")
    suspend fun deletePackage(pkg: String)
}
