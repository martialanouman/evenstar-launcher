package app.evenstar.domain.apps

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.Clock
import app.evenstar.domain.usage.LaunchEvent
import app.evenstar.domain.usage.LaunchEventStore

/** Ouvre une app et compte l'ouverture. */
class LaunchApp(
    private val launcher: AppLauncher,
    private val events: LaunchEventStore,
    private val clock: Clock
) {
    suspend operator fun invoke(key: AppKey, origin: LaunchOrigin) {
        launcher.launch(key, origin)
        events.record(LaunchEvent(key, clock.now()))
    }
}
