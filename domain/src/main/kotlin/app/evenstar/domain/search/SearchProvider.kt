package app.evenstar.domain.search

fun interface SearchProvider {
    suspend fun search(query: String): List<SearchResult>
}
