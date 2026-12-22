package app.evenstar.domain.fakes

import app.evenstar.domain.common.Clock
import app.evenstar.domain.pause.PauseGate

/** Barrière sans aucune règle : toutes les apps s'ouvrent directement. */
fun noPauseGate(clock: Clock) =
    PauseGate(InMemoryPauseRuleStore(), InMemoryPauseEventStore(), InMemorySettingsStore(), clock)
