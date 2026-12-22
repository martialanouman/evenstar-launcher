package app.evenstar.domain.pause

import app.evenstar.domain.common.AppKey
import java.time.Duration
import kotlinx.coroutines.flow.first

data class Interception(val key: AppKey, val delay: Duration)

/**
 * « Pause partout » : une app sous pause qui passe au premier plan hors d'Evenstar (notification,
 * apps récentes). Une app ouverte par Evenstar a déjà passé la barrière : sa session court.
 */
class ShouldInterceptForeground(
    private val rules: PauseRuleStore,
    private val gate: PauseGate,
    /** Evenstar affiche la pause : il ne peut pas se l'imposer. */
    private val ownPackage: String
) {
    private var foreground: String? = null

    /** Appelé à chaque changement de fenêtre : une app n'est interceptée qu'à son arrivée. */
    suspend operator fun invoke(packageName: String): Interception? {
        if (packageName == foreground) return null
        foreground = packageName
        if (packageName == ownPackage) return null
        // ponytail: le service ne voit que le paquet ; une app en double profil prend la 1re règle.
        val key = rules.rules.first().firstOrNull { it.active && it.key.packageName == packageName }
            ?.key ?: return null
        val decision = gate.check(key) as? GateDecision.ShowPause ?: return null
        return Interception(key, decision.delay)
    }
}
