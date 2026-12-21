package app.evenstar.domain.contracts

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.usage.LaunchEvent
import app.evenstar.domain.usage.LaunchEventStore
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Contrat de [LaunchEventStore], exécuté contre le fake et contre Room. */
abstract class LaunchEventStoreContract {
    protected abstract fun newStore(): LaunchEventStore

    private val t0 = Instant.parse("2026-12-01T10:00:00Z")
    private val a = AppKey("pkg.a", "Main", UserProfileKind.PERSONAL)
    private val b = AppKey("pkg.b", "Main", UserProfileKind.PERSONAL)
    private val aWork = a.copy(profile = UserProfileKind.WORK)

    private fun at(minutes: Long) = t0 + Duration.ofMinutes(minutes)

    private suspend fun LaunchEventStore.recordAll(vararg events: Pair<AppKey, Long>) =
        events.forEach { (key, minutes) -> record(LaunchEvent(key, at(minutes))) }

    @Test
    fun `scores count events since given instant`() = runTest {
        val store = newStore()
        store.recordAll(a to 0, a to 10, a to 20, b to 20)

        val scores = store.scoresSince(at(10)).first()

        assertEquals(2, scores[a])
        assertEquals(1, scores[b])
    }

    @Test
    fun `recent returns distinct keys newest first`() = runTest {
        val store = newStore()
        store.recordAll(a to 0, b to 1, a to 2)

        assertEquals(listOf(a, b), store.recent(5).first())
        assertEquals(listOf(a), store.recent(1).first())
    }

    @Test
    fun `purgeBefore removes only older events`() = runTest {
        val store = newStore()
        store.recordAll(a to 0, b to 10)

        store.purgeBefore(at(10))

        assertEquals(listOf(b), store.recent(5).first())
    }

    @Test
    fun `deleteFor removes every event of a package in all profiles`() = runTest {
        val store = newStore()
        store.recordAll(a to 0, aWork to 1, b to 2)

        store.deleteFor("pkg.a")

        assertEquals(listOf(b), store.recent(5).first())
    }

    @Test
    fun `same package in two profiles is two keys`() = runTest {
        val store = newStore()
        store.recordAll(a to 0, aWork to 1, aWork to 2)

        val scores = store.scoresSince(t0).first()

        assertEquals(1, scores[a])
        assertEquals(2, scores[aWork])
    }
}
