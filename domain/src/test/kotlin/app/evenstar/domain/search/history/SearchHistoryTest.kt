package app.evenstar.domain.search.history

import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemorySearchHistoryStore
import app.evenstar.domain.fakes.InMemorySettingsStore
import app.evenstar.domain.search.HistoryResult
import app.evenstar.domain.settings.Settings
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SearchHistoryTest {
    private val clock = FakeClock(Instant.parse("2026-12-01T10:00:00Z"))
    private val store = InMemorySearchHistoryStore()
    private val settings = InMemorySettingsStore()
    private val record = RecordSearch(store, settings, clock)
    private val provider = HistorySearchProvider(store)

    @Test
    fun `empty query shows history newest first`() = runTest {
        record("météo")
        clock.advanceBy(Duration.ofSeconds(1))
        record("  lofi ")

        assertEquals(listOf(HistoryResult("lofi"), HistoryResult("météo")), provider.search(""))
        assertEquals(emptyList<Any>(), provider.search("l"))
    }

    @Test
    fun `blank query is not recorded`() = runTest {
        record("  ")

        assertEquals(emptyList<String>(), store.recent(5))
    }

    @Test
    fun `history disabled records nothing`() = runTest {
        settings.update { it.copy(historyEnabled = false) }

        record("lofi")

        assertEquals(emptyList<String>(), store.recent(5))
    }

    @Test
    fun `disabling history clears it`() = runTest {
        record("lofi")

        SetSearchHistoryEnabled(settings, store)(false)

        assertEquals(emptyList<String>(), store.recent(5))
        assertFalse(settings.settings.first().historyEnabled)
    }

    @Test
    fun `history is on by default`() = assertEquals(true, Settings().historyEnabled)
}
