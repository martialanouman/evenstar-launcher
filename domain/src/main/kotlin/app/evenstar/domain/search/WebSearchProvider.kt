package app.evenstar.domain.search

object WebSearchProvider : SearchProvider {
    override suspend fun search(query: String): List<SearchResult> =
        if (query.isBlank()) emptyList() else listOf(WebResult(query.trim()))
}
