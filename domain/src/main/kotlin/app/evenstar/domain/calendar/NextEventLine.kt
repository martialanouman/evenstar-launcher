package app.evenstar.domain.calendar

import java.time.LocalTime

enum class EventDay { TODAY, TOMORROW }

/** « 14:30 · Dentiste » sous l'heure. [time] null : journée entière. */
data class NextEventLine(val title: String, val day: EventDay, val time: LocalTime?)
