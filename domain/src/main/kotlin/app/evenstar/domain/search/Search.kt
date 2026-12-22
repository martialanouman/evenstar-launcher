package app.evenstar.domain.search

import app.evenstar.domain.common.EvenstarRules
import java.time.Duration
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.mapLatest

/** Interroge les fournisseurs en parallèle ; une nouvelle saisie annule la précédente. */
class Search(
    private val providers: List<SearchProvider>,
    private val debounce: Duration = EvenstarRules.SEARCH_DEBOUNCE
) {
    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    operator fun invoke(queries: Flow<String>): Flow<List<SectionResults>> = queries
        .debounce(debounce.toMillis())
        .mapLatest { query ->
            coroutineScope { providers.map { async { searchSafely(it, query) } }.awaitAll() }
                .flatten()
                .groupBy { it.section }
                .toSortedMap()
                .map { (section, results) ->
                    SectionResults(section, results.sortedByDescending { it.score })
                }
        }

    // Un fournisseur en panne ne doit pas vider les autres sections.
    @Suppress("TooGenericExceptionCaught")
    private suspend fun searchSafely(provider: SearchProvider, query: String) = try {
        provider.search(query)
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        emptyList()
    }
}
