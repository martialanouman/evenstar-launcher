package app.evenstar.domain.fakes

import app.evenstar.domain.calendar.CalendarEvent
import app.evenstar.domain.calendar.CalendarSource
import app.evenstar.domain.permissions.PermissionStatus
import java.time.Duration
import java.time.Instant

/** Rend tous ses événements, sans filtre : la fenêtre est la règle du domaine. */
class FakeCalendarSource(
    var events: List<CalendarEvent> = emptyList(),
    var permission: PermissionStatus = PermissionStatus.GRANTED
) : CalendarSource {
    override fun permission() = permission

    override suspend fun events(from: Instant, within: Duration) = events
}
