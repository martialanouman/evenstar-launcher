package app.evenstar.domain.calendar

import app.evenstar.domain.fakes.FakeCalendarSource
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.permissions.PermissionStatus
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NextEventTest {
    // 10:00 à Paris.
    private val now = Instant.parse("2026-12-21T09:00:00Z")
    private val clock = FakeClock(now)
    private val source = FakeCalendarSource()
    private val nextEvent = NextEvent(source, clock)

    private fun timed(title: String, inHours: Long) = CalendarEvent(
        title,
        now + Duration.ofHours(inHours),
        now + Duration.ofHours(inHours + 1),
        allDay = false
    )

    /** Journée entière du 21 décembre, heure de Paris. */
    private val holiday = CalendarEvent(
        "Congé",
        Instant.parse("2026-12-20T23:00:00Z"),
        Instant.parse("2026-12-21T23:00:00Z"),
        allDay = true
    )

    @Test
    fun `next event within 24 h shown`() = runTest {
        source.events = listOf(timed("Réunion", 6), timed("Dentiste", 4))

        assertEquals(NextEventLine("Dentiste", EventDay.TODAY, LocalTime.of(14, 0)), nextEvent())
    }

    @Test
    fun `event in 25 h hidden`() = runTest {
        source.events = listOf(timed("Dentiste", 25))

        assertNull(nextEvent())
    }

    @Test
    fun `event tomorrow is marked tomorrow`() = runTest {
        source.events = listOf(timed("Dentiste", 20))

        assertEquals(NextEventLine("Dentiste", EventDay.TOMORROW, LocalTime.of(6, 0)), nextEvent())
    }

    @Test
    fun `event already started is skipped`() = runTest {
        source.events = listOf(timed("Réunion", -1), timed("Dentiste", 4))

        assertEquals("Dentiste", nextEvent()?.title)
    }

    @Test
    fun `all-day event shown as today`() = runTest {
        source.events = listOf(holiday)

        assertEquals(NextEventLine("Congé", EventDay.TODAY, null), nextEvent())
    }

    @Test
    fun `timed event comes before all-day event`() = runTest {
        source.events = listOf(holiday, timed("Dentiste", 4))

        assertEquals("Dentiste", nextEvent()?.title)
    }

    @Test
    fun `permission denied hides line`() = runTest {
        source.events = listOf(timed("Dentiste", 4))
        source.permission = PermissionStatus.DENIED

        assertNull(nextEvent())
    }
}
