package app.evenstar.domain.pause

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryPauseEventStore
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CompletePauseTest {
    @Test
    fun `records the outcome at clock time`() = runTest {
        val now = Instant.parse("2026-12-21T10:00:00Z")
        val events = InMemoryPauseEventStore()
        val key = AppKey("pkg.youtube", "Main", UserProfileKind.PERSONAL)

        CompletePause(events, FakeClock(now))(key, PauseOutcome.OPENED, "Me détendre", 10)

        assertEquals(
            listOf(PauseEvent(key, now, PauseOutcome.OPENED, "Me détendre", 10)),
            events.events.value
        )
    }
}
