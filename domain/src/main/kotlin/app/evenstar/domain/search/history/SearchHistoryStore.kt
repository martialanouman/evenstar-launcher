package app.evenstar.domain.search.history

import java.time.Instant

interface SearchHistoryStore {
    /** Une recherche déjà présente n'est pas dupliquée : elle remonte en tête. */
    suspend fun record(text: String, at: Instant)

    /** Plus récentes d'abord. */
    suspend fun recent(limit: Int): List<String>

    suspend fun clear()
}
