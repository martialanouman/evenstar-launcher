package app.evenstar.domain.pause

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryPauseEventStore
import app.evenstar.domain.fakes.RecordingPauseReminder
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CompletePauseTest {
    private val now = Instant.parse("2026-12-21T10:00:00Z")
    private val events = InMemoryPauseEventStore()
    private val reminder = RecordingPauseReminder()
    private val key = AppKey("pkg.youtube", "Main", UserProfileKind.PERSONAL)
    private val completePause = CompletePause(events, reminder, FakeClock(now))

    @Test
    fun `records the outcome at clock time`() = runTest {
        completePause(key, PauseOutcome.OPENED, "Me détendre", 10)

        assertEquals(
            listOf(PauseEvent(key, now, PauseOutcome.OPENED, "Me détendre", 10)),
            events.events.value
        )
    }

    @Test
    fun `opening for 10 min schedules reminder at now + 10 min`() = runTest {
        completePause(key, PauseOutcome.OPENED, "Me détendre", 10)

        assertEquals(listOf(key to now + Duration.ofMinutes(10)), reminder.scheduled)
    }

    @Test
    fun `giving up schedules nothing`() = runTest {
        completePause(key, PauseOutcome.GAVE_UP, null, null)

        assertEquals(emptyList<Pair<AppKey, Instant>>(), reminder.scheduled)
    }
}
