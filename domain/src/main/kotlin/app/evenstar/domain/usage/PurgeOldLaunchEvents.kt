package app.evenstar.domain.usage

import app.evenstar.domain.common.Clock
import app.evenstar.domain.common.EvenstarRules
import java.time.LocalDate

/** Oublie les ouvertures hors de la fenêtre d'usage, au plus une fois par jour local. */
class PurgeOldLaunchEvents(private val store: LaunchEventStore, private val clock: Clock) {
    // ponytail: mémorisé en mémoire, donc une purge de plus à chaque redémarrage du processus.
    // Sans effet (DELETE idempotent) ; persister la date si la purge devient coûteuse.
    private var lastRun: LocalDate? = null

    suspend operator fun invoke() {
        val today = LocalDate.ofInstant(clock.now(), clock.zone())
        if (lastRun == today) return
        store.purgeBefore(clock.now() - EvenstarRules.USAGE_WINDOW)
        lastRun = today
    }
}
