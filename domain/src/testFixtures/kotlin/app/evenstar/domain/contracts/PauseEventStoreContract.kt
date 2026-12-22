package app.evenstar.domain.contracts

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.pause.PauseEvent
import app.evenstar.domain.pause.PauseEventStore
import app.evenstar.domain.pause.PauseOutcome
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Contrat de [PauseEventStore], exécuté contre le fake et contre Room. */
abstract class PauseEventStoreContract {
    protected abstract fun newStore(): PauseEventStore

    private val t0 = Instant.parse("2026-12-01T10:00:00Z")
    private val a = AppKey("pkg.a", "Main", UserProfileKind.PERSONAL)
    private val b = AppKey("pkg.b", "Main", UserProfileKind.WORK)

    private fun at(minutes: Long) = t0 + Duration.ofMinutes(minutes)

    @Test
    fun `events since an instant keep every field`() = runTest {
        val store = newStore()
        val gaveUp = PauseEvent(a, at(10), PauseOutcome.GAVE_UP, null, null)
        val opened = PauseEvent(b, at(20), PauseOutcome.OPENED, "Un besoin précis", 5)
        store.record(PauseEvent(a, at(0), PauseOutcome.OPENED, null, 10))
        store.record(gaveUp)
        store.record(opened)

        assertEquals(listOf(gaveUp, opened), store.eventsSince(at(10)).first())
    }

    @Test
    fun `removePackage removes its events`() = runTest {
        val store = newStore()
        store.record(PauseEvent(a, at(0), PauseOutcome.GAVE_UP, null, null))
        store.record(PauseEvent(b, at(1), PauseOutcome.GAVE_UP, null, null))

        store.removePackage("pkg.a")

        assertEquals(listOf("pkg.b"), store.eventsSince(t0).first().map { it.key.packageName })
    }
}
