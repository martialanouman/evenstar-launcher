package app.evenstar.domain.search.keywords

import app.evenstar.domain.search.KeywordResult
import app.evenstar.domain.search.SearchProvider
import app.evenstar.domain.search.SearchResult
import kotlinx.coroutines.flow.first

/** Premier mot = mot-clé, le reste = texte à chercher. */
class KeywordSearchProvider(private val store: KeywordStore) : SearchProvider {
    override suspend fun search(query: String): List<SearchResult> {
        val parts = query.trim().split(WHITESPACE, limit = 2)
        if (parts.size < 2) return emptyList()
        val keyword = store.keywords.first()
            .find { it.keyword.equals(parts[0], ignoreCase = true) }
            ?: return emptyList()
        return listOf(KeywordResult(keyword, parts[1]))
    }

    private companion object {
        val WHITESPACE = Regex("\\s+")
    }
}
