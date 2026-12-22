package app.evenstar.domain.search.keywords

import kotlinx.coroutines.flow.Flow

interface KeywordStore {
    val keywords: Flow<List<Keyword>>

    /** Remplace le mot-clé s'il existe déjà. */
    suspend fun save(keyword: Keyword)

    suspend fun delete(keyword: String)
}
