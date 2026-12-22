package app.evenstar.domain.pause

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryPauseEventStore
import java.time.Instant
import java.time.ZonedDateTime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class PauseCountersTest {
    private val youtube = AppKey("pkg.youtube", "Main", UserProfileKind.PERSONAL)
    private val events = InMemoryPauseEventStore()

    private fun paris(text: String): Instant =
        ZonedDateTime.parse("$text+01:00[Europe/Paris]").toInstant()

    private suspend fun record(at: String, outcome: PauseOutcome) =
        events.record(PauseEvent(youtube, paris(at), outcome, null, null))

    @Test
    fun `gave up is counted since monday and opens since midnight`() = runTest {
        // Lundi 21 décembre 2026.
        record("2026-12-20T20:00", PauseOutcome.GAVE_UP) // dimanche : semaine passée
        record("2026-12-21T09:00", PauseOutcome.GAVE_UP)
        record("2026-12-22T08:00", PauseOutcome.GAVE_UP)
        record("2026-12-21T09:30", PauseOutcome.OPENED) // hier
        record("2026-12-22T09:00", PauseOutcome.OPENED)

        val counts = PauseCounters(events, FakeClock(paris("2026-12-22T10:00")))().first()

        assertEquals(2, counts.gaveUpThisWeek)
        assertEquals(1, counts.openedToday(youtube))
        assertEquals(0, counts.openedToday(youtube.copy(packageName = "pkg.other")))
        assertEquals(1, counts.openedTodayTotal)
    }
}
