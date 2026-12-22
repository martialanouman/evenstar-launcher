package app.evenstar.domain.apps

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.Clock
import app.evenstar.domain.pause.GateDecision
import app.evenstar.domain.pause.PauseGate
import app.evenstar.domain.usage.LaunchEvent
import app.evenstar.domain.usage.LaunchEventStore

/** Ouvre une app et compte l'ouverture, sauf si elle passe d'abord par la pause. */
class LaunchApp(
    private val launcher: AppLauncher,
    private val events: LaunchEventStore,
    private val gate: PauseGate,
    private val clock: Clock
) {
    suspend operator fun invoke(key: AppKey, origin: LaunchOrigin): GateDecision {
        val decision = gate.check(key)
        if (decision == GateDecision.Launch) {
            launcher.launch(key, origin)
            events.record(LaunchEvent(key, clock.now()))
        }
        return decision
    }
}
