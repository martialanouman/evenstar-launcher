package app.evenstar.domain.pause

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryPauseEventStore
import app.evenstar.domain.fakes.InMemoryPauseRuleStore
import app.evenstar.domain.fakes.InMemorySettingsStore
import app.evenstar.domain.settings.Settings
import java.time.Duration
import java.time.Instant
import java.time.ZonedDateTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class PauseGateTest {
    private val youtube = AppKey("pkg.youtube", "Main", UserProfileKind.PERSONAL)
    private val notes = AppKey("pkg.notes", "Main", UserProfileKind.PERSONAL)
    private val rules = InMemoryPauseRuleStore(listOf(PauseRule(youtube, active = true)))
    private val events = InMemoryPauseEventStore()
    private val settings = InMemorySettingsStore(Settings(pauseBaseDelaySeconds = 5))

    private fun paris(text: String): Instant =
        ZonedDateTime.parse("$text+01:00[Europe/Paris]").toInstant()

    private fun gate(now: Instant) = PauseGate(rules, events, settings, FakeClock(now))

    private suspend fun opened(at: Instant, minutes: Int = 5) =
        events.record(PauseEvent(youtube, at, PauseOutcome.OPENED, "Me détendre", minutes))

    private fun pause(seconds: Long) = GateDecision.ShowPause(Duration.ofSeconds(seconds))

    @Test
    fun `app without rule launches directly`() = runTest {
        assertEquals(GateDecision.Launch, gate(paris("2026-12-21T10:00")).check(notes))
    }

    @Test
    fun `inactive rule launches directly`() = runTest {
        rules.set(PauseRule(youtube, active = false))

        assertEquals(GateDecision.Launch, gate(paris("2026-12-21T10:00")).check(youtube))
    }

    @Test
    fun `first opening of the day waits the base delay`() = runTest {
        assertEquals(pause(5), gate(paris("2026-12-21T10:00")).check(youtube))
    }

    @Test
    fun `each opening today adds 2 s`() = runTest {
        opened(paris("2026-12-21T08:00"))
        opened(paris("2026-12-21T09:00"))

        assertEquals(pause(9), gate(paris("2026-12-21T10:00")).check(youtube))
    }

    @Test
    fun `opens are counted since local midnight`() = runTest {
        opened(paris("2026-12-20T23:59"))
        opened(paris("2026-12-21T00:01"))

        assertEquals(pause(7), gate(paris("2026-12-21T10:00")).check(youtube))
    }

    @Test
    fun `local midnight holds on the day clocks go forward`() = runTest {
        // 29 mars 2026 : 02:00 devient 03:00 à Paris, le jour ne dure que 23 h.
        opened(Instant.parse("2026-03-28T22:59:00Z")) // 23:59 la veille
        opened(Instant.parse("2026-03-28T23:30:00Z")) // 00:30 le jour même

        assertEquals(pause(7), gate(Instant.parse("2026-03-29T08:00:00Z")).check(youtube))
    }

    @Test
    fun `accepted session still running lets app through`() = runTest {
        opened(paris("2026-12-21T09:56"), minutes = 10)

        assertEquals(GateDecision.Launch, gate(paris("2026-12-21T10:00")).check(youtube))
    }

    @Test
    fun `session started before midnight still lets app through`() = runTest {
        opened(paris("2026-12-20T23:55"), minutes = 20)

        assertEquals(GateDecision.Launch, gate(paris("2026-12-21T00:05")).check(youtube))
    }

    @Test
    fun `expired session asks again`() = runTest {
        opened(paris("2026-12-21T09:49"), minutes = 10)

        assertEquals(pause(7), gate(paris("2026-12-21T10:00")).check(youtube))
    }

    @Test
    fun `pause outside schedule launches directly`() = runTest {
        settings.update { it.copy(pauseSchedule = PauseSchedule.EVENING) }

        assertEquals(GateDecision.Launch, gate(paris("2026-12-21T12:00")).check(youtube))
    }

    @Test
    fun `evening schedule covers the small hours`() = runTest {
        settings.update { it.copy(pauseSchedule = PauseSchedule.EVENING) }

        assertEquals(pause(5), gate(paris("2026-12-21T01:00")).check(youtube))
        assertEquals(pause(5), gate(paris("2026-12-21T21:00")).check(youtube))
    }
}
