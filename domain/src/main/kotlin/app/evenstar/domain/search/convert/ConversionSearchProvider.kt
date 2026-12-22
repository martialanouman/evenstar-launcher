package app.evenstar.domain.search.convert

import app.evenstar.domain.search.ConversionResult
import app.evenstar.domain.search.SearchProvider
import app.evenstar.domain.search.SearchResult

object ConversionSearchProvider : SearchProvider {
    override suspend fun search(query: String): List<SearchResult> =
        listOfNotNull(UnitConverter.parse(query)?.let(::ConversionResult))
}
