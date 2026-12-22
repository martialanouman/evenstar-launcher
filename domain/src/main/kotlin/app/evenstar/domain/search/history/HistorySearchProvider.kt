package app.evenstar.domain.search.history

import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.search.HistoryResult
import app.evenstar.domain.search.SearchProvider
import app.evenstar.domain.search.SearchResult

/** Champ vide : les dernières recherches. */
class HistorySearchProvider(private val store: SearchHistoryStore) : SearchProvider {
    override suspend fun search(query: String): List<SearchResult> = if (query.isBlank()) {
        store.recent(EvenstarRules.SEARCH_HISTORY_SIZE).map(::HistoryResult)
    } else {
        emptyList()
    }
}
