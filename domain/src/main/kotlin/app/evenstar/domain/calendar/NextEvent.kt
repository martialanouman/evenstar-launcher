package app.evenstar.domain.calendar

import app.evenstar.domain.common.Clock
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.permissions.PermissionStatus
import java.time.LocalDate

/**
 * Prochain événement des 24 h : le prochain rendez-vous à venir, sinon une journée entière en
 * cours ou à venir. Sans autorisation, rien.
 */
class NextEvent(private val source: CalendarSource, private val clock: Clock) {
    suspend operator fun invoke(): NextEventLine? {
        if (source.permission() != PermissionStatus.GRANTED) return null
        val now = clock.now()
        val until = now + EvenstarRules.AGENDA_WINDOW
        val events = source.events(now, EvenstarRules.AGENDA_WINDOW)
        val event = events.filter { !it.allDay && it.start >= now && it.start < until }
            .minByOrNull { it.start }
            ?: events.filter { it.allDay && it.start < until && it.end > now }
                .minByOrNull { it.start }
            ?: return null
        val start = event.start.atZone(clock.zone())
        val day = if (start.toLocalDate() > LocalDate.ofInstant(now, clock.zone())) {
            EventDay.TOMORROW
        } else {
            EventDay.TODAY
        }
        return NextEventLine(event.title, day, start.toLocalTime().takeUnless { event.allDay })
    }
}
