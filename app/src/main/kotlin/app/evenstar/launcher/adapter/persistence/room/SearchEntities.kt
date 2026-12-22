package app.evenstar.launcher.adapter.persistence.room

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(tableName = "search_keyword")
data class KeywordEntity(@PrimaryKey val keyword: String, val template: String, val label: String)

/** Une ligne par texte : refaire une recherche ne fait que mettre `at` à jour. */
@Entity(tableName = "search_history", indices = [Index("text", unique = true), Index("at")])
data class SearchHistoryEntity(
    val text: String,
    /** Epoch ms. */
    val at: Long,
    @PrimaryKey(autoGenerate = true) val id: Long = 0
)
