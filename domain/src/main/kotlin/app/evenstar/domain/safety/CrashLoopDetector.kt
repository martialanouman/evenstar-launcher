package app.evenstar.domain.safety

import app.evenstar.domain.common.Clock
import app.evenstar.domain.common.EvenstarRules

/** Détecte une boucle de plantages : au-delà, Evenstar s'ouvre sur l'écran de secours. */
class CrashLoopDetector(private val log: CrashLog, private val clock: Clock) {
    fun recordCrash() = log.append(clock.now())

    fun shouldEnterSafeMode(): Boolean {
        val since = clock.now() - EvenstarRules.CRASH_LOOP_WINDOW
        return log.crashes().count { it >= since } >= EvenstarRules.CRASH_LOOP_COUNT
    }

    fun reset() = log.clear()
}
