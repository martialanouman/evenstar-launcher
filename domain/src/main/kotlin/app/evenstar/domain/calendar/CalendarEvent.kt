package app.evenstar.domain.calendar

import java.time.Instant

/** Occurrence d'un événement. Journée entière : de minuit à minuit, heure locale. */
data class CalendarEvent(
    val title: String,
    val start: Instant,
    val end: Instant,
    val allDay: Boolean
)
