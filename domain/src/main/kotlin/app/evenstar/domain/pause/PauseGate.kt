package app.evenstar.domain.pause

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.Clock
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.settings.SettingsStore
import java.time.Duration
import java.time.LocalTime
import kotlinx.coroutines.flow.first

sealed interface GateDecision {
    data object Launch : GateDecision

    data class ShowPause(val delay: Duration) : GateDecision
}

/** Décide si l'ouverture d'une app passe par la pause consciente. */
class PauseGate(
    private val rules: PauseRuleStore,
    private val events: PauseEventStore,
    private val settings: SettingsStore,
    private val clock: Clock
) {
    suspend fun check(key: AppKey): GateDecision {
        if (rules.rules.first().none { it.key == key && it.active }) return GateDecision.Launch
        val settings = settings.settings.first()
        val now = clock.now()
        if (!settings.pauseSchedule.covers(LocalTime.ofInstant(now, clock.zone()))) {
            return GateDecision.Launch
        }
        val today = clock.startOfToday()
        // Une session ouverte avant minuit peut courir encore.
        val since = minOf(today, now - LONGEST_SESSION)
        val opened = events.eventsSince(since).first()
            .filter { it.key == key && it.outcome == PauseOutcome.OPENED }
        val sessionRunning = opened.any { e ->
            e.durationMinutes != null && now < e.at + Duration.ofMinutes(e.durationMinutes.toLong())
        }
        if (sessionRunning) return GateDecision.Launch
        val base = Duration.ofSeconds(settings.pauseBaseDelaySeconds.toLong())
        return GateDecision.ShowPause(
            PauseDelayPolicy.delayFor(
                opened.count {
                    it.at >= today
                },
                base
            )
        )
    }

    private companion object {
        val LONGEST_SESSION: Duration =
            Duration.ofMinutes(EvenstarRules.PAUSE_DURATIONS_MIN.max().toLong())
    }
}
