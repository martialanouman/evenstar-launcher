package app.evenstar.domain.pause

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.Clock

/** Enregistre l'issue d'une pause. Le rappel de fin de session arrive avec le PR 14. */
class CompletePause(private val events: PauseEventStore, private val clock: Clock) {
    suspend operator fun invoke(
        key: AppKey,
        outcome: PauseOutcome,
        intention: String?,
        durationMinutes: Int?
    ) = events.record(PauseEvent(key, clock.now(), outcome, intention, durationMinutes))
}
