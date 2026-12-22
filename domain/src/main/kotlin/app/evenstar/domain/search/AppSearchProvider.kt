package app.evenstar.domain.search

import app.evenstar.domain.apps.AppCatalog
import app.evenstar.domain.common.FrenchCollation

/** Apps du catalogue triées par libellé ; [Search] les reclasse ensuite par score. */
class AppSearchProvider(private val catalog: AppCatalog) : SearchProvider {
    override suspend fun search(query: String): List<SearchResult> = catalog.apps.value
        .sortedWith(compareBy(FrenchCollation.comparator) { it.label })
        .mapNotNull { app -> FuzzyMatcher.score(query, app.label)?.let { AppResult(app, it) } }
}
