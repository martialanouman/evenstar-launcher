package app.evenstar.domain.search.calc

import app.evenstar.domain.search.CalcResult
import app.evenstar.domain.search.SearchProvider
import app.evenstar.domain.search.SearchResult

object CalcSearchProvider : SearchProvider {
    override suspend fun search(query: String): List<SearchResult> =
        if (Calculator.looksLikeExpression(query)) {
            listOfNotNull(Calculator.evaluate(query)?.let(::CalcResult))
        } else {
            emptyList()
        }
}
