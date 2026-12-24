package app.evenstar.launcher.adapter.persistence.room

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM favorite_profile ORDER BY id")
    fun profiles(): Flow<List<FavoriteProfileEntity>>

    /** Rend l'id inséré, ou -1 si la ligne existait et a été mise à jour. */
    @Upsert
    suspend fun upsert(profile: FavoriteProfileEntity): Long

    @Query("DELETE FROM favorite_profile WHERE id = :id")
    suspend fun delete(id: Long)

    /** Emporte aussi tous les favoris (clé étrangère en cascade). */
    @Query("DELETE FROM favorite_profile")
    suspend fun deleteAll()
}
