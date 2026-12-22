package app.evenstar.domain.pause

import app.evenstar.domain.common.AppKey
import java.time.Instant

/** Rappel de fin de session ; un nouveau rappel pour la même app remplace l'ancien. */
interface PauseReminderScheduler {
    fun schedule(key: AppKey, at: Instant)
}
