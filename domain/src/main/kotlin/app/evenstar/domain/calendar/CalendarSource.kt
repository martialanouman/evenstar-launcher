package app.evenstar.domain.calendar

import app.evenstar.domain.permissions.PermissionStatus
import java.time.Duration
import java.time.Instant

interface CalendarSource {
    fun permission(): PermissionStatus

    /** Occurrences qui chevauchent [from, from + within], dans n'importe quel ordre. */
    suspend fun events(from: Instant, within: Duration): List<CalendarEvent>
}
