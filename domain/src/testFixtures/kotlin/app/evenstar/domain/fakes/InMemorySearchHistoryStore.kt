package app.evenstar.domain.fakes

import app.evenstar.domain.search.history.SearchHistoryStore
import java.time.Instant

class InMemorySearchHistoryStore : SearchHistoryStore {
    private val entries = mutableMapOf<String, Instant>()

    override suspend fun record(text: String, at: Instant) {
        entries[text] = at
    }

    override suspend fun recent(limit: Int): List<String> =
        entries.entries.sortedByDescending { it.value }.take(limit).map { it.key }

    override suspend fun clear() = entries.clear()
}
