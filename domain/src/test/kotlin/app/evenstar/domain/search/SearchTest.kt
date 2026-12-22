package app.evenstar.domain.search

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeAppCatalog
import app.evenstar.domain.fakes.InMemorySearchHistoryStore
import app.evenstar.domain.search.calc.CalcSearchProvider
import app.evenstar.domain.search.history.HistorySearchProvider
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchTest {
    private fun app(label: String) =
        InstalledApp(AppKey("pkg.$label", "Main", UserProfileKind.PERSONAL), label)

    private val apps = AppSearchProvider(
        FakeAppCatalog(listOf(app("Google Maps"), app("Gmail"), app("WhatsApp")))
    )
    private val search = Search(listOf(WebSearchProvider, apps), Duration.ZERO)

    @Test
    fun `apps are ranked by score then label, web result is always last`() = runTest {
        val sections = search(flowOf("gm")).toList().last()

        assertEquals(listOf(SearchSection.APPS, SearchSection.WEB), sections.map { it.section })
        assertEquals(
            listOf("Gmail", "Google Maps"),
            sections.first().results.map { (it as AppResult).app.label }
        )
        assertEquals(WebResult("gm"), sections.last().results.single())
    }

    @Test
    fun `new query cancels previous`() = runTest {
        val slow = SearchProvider { query ->
            if (query == "a") delay(1_000)
            listOf(WebResult(query))
        }
        val queries = flow {
            emit("a")
            delay(10)
            emit("b")
        }

        val emitted = Search(listOf(slow), Duration.ZERO)(queries).toList()

        assertEquals(
            listOf(listOf(SectionResults(SearchSection.WEB, listOf(WebResult("b"))))),
            emitted
        )
    }

    @Test
    fun `provider failure does not break others`() = runTest {
        val broken = SearchProvider { error("boom") }

        val sections = Search(listOf(broken, apps), Duration.ZERO)(flowOf("wa")).toList().last()

        assertEquals("WhatsApp", (sections.single().results.single() as AppResult).app.label)
    }

    @Test
    fun `blank query returns no results`() = runTest {
        assertEquals(emptyList<SectionResults>(), search(flowOf("  ")).toList().last())
    }

    @Test
    fun `calculation comes first`() = runTest {
        val sections = Search(listOf(WebSearchProvider, CalcSearchProvider), Duration.ZERO)(
            flowOf("12*3")
        ).toList().last()

        assertEquals(listOf(SearchSection.CALC, SearchSection.WEB), sections.map { it.section })
    }

    @Test
    fun `blank query shows only the history`() = runTest {
        val history = InMemorySearchHistoryStore().apply { record("lofi", Instant.EPOCH) }
        val withHistory =
            Search(listOf(HistorySearchProvider(history), apps, WebSearchProvider), Duration.ZERO)

        assertEquals(
            listOf(SectionResults(SearchSection.HISTORY, listOf(HistoryResult("lofi")))),
            withHistory(flowOf("")).toList().last()
        )
    }
}
