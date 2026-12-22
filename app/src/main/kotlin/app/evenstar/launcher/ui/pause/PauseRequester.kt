package app.evenstar.launcher.ui.pause

import app.evenstar.domain.apps.LaunchApp
import app.evenstar.domain.apps.LaunchOrigin
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.pause.GateDecision
import java.time.Duration

/** Affiche la pause consciente avant d'ouvrir une app. */
fun interface PauseRequester {
    fun request(key: AppKey, origin: LaunchOrigin, delay: Duration)
}

/** Ouvre l'app, ou passe la main à la pause si la barrière l'exige. */
suspend fun LaunchApp.orPause(key: AppKey, origin: LaunchOrigin, pause: PauseRequester) {
    val decision = this(key, origin)
    if (decision is GateDecision.ShowPause) pause.request(key, origin, decision.delay)
}
