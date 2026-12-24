package app.evenstar.launcher.adapter.persistence.room

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SearchDao {
    @Query("SELECT * FROM search_keyword ORDER BY keyword")
    fun keywords(): Flow<List<KeywordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveKeyword(keyword: KeywordEntity)

    @Query("DELETE FROM search_keyword WHERE keyword = :keyword")
    suspend fun deleteKeyword(keyword: String)

    @Query("DELETE FROM search_keyword")
    suspend fun deleteAllKeywords()

    @Query(
        "INSERT INTO search_history (text, at) VALUES (:text, :at) " +
            "ON CONFLICT(text) DO UPDATE SET at = excluded.at"
    )
    suspend fun record(text: String, at: Long)

    @Query("SELECT text FROM search_history ORDER BY at DESC LIMIT :limit")
    suspend fun recent(limit: Int): List<String>

    @Query("DELETE FROM search_history")
    suspend fun clearHistory()
}
