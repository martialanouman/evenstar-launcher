package app.evenstar.domain.pause

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.Clock
import java.time.Duration

/** Enregistre l'issue d'une pause. */
class CompletePause(
    private val events: PauseEventStore,
    private val reminder: PauseReminderScheduler,
    private val clock: Clock
) {
    suspend operator fun invoke(
        key: AppKey,
        outcome: PauseOutcome,
        intention: String?,
        durationMinutes: Int?
    ) {
        val now = clock.now()
        events.record(PauseEvent(key, now, outcome, intention, durationMinutes))
        if (outcome == PauseOutcome.OPENED && durationMinutes != null) {
            reminder.schedule(key, now + Duration.ofMinutes(durationMinutes.toLong()))
        }
    }
}
