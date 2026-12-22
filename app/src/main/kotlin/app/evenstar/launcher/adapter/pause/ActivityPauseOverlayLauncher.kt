package app.evenstar.launcher.adapter.pause

import android.content.Context
import android.content.Intent
import app.evenstar.domain.pause.Interception
import app.evenstar.launcher.MainActivity
import java.util.concurrent.atomic.AtomicReference

/**
 * Ouvre la pause d'Evenstar par-dessus l'app interceptée. La demande reste en mémoire, pas dans
 * l'intent : une autre app ne peut pas déclencher une pause en ouvrant l'accueil.
 */
class ActivityPauseOverlayLauncher(private val context: Context) {
    private val pending = AtomicReference<Interception?>()

    fun show(interception: Interception) {
        pending.set(interception)
        context.startActivity(
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    /** La demande en attente, une seule fois. */
    fun take(): Interception? = pending.getAndSet(null)
}
