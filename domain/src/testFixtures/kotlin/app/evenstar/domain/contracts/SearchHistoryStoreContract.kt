package app.evenstar.domain.contracts

import app.evenstar.domain.search.history.SearchHistoryStore
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

abstract class SearchHistoryStoreContract {
    protected abstract fun newStore(): SearchHistoryStore

    private val t0 = Instant.parse("2026-12-01T10:00:00Z")

    @Test
    fun `recent lists newest first, up to the limit`() = runTest {
        val store = newStore()
        listOf("a", "b", "c").forEachIndexed { i, text ->
            store.record(text, t0.plusSeconds(i * 1L))
        }

        assertEquals(listOf("c", "b"), store.recent(2))
    }

    @Test
    fun `duplicate entries are merged`() = runTest {
        val store = newStore()
        store.record("lofi", t0)
        store.record("météo", t0.plusSeconds(1))
        store.record("lofi", t0.plusSeconds(2))

        assertEquals(listOf("lofi", "météo"), store.recent(5))
    }

    @Test
    fun `clear empties the history`() = runTest {
        val store = newStore()
        store.record("lofi", t0)

        store.clear()

        assertEquals(emptyList<String>(), store.recent(5))
    }
}
