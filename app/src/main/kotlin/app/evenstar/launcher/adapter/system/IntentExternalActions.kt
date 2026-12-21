package app.evenstar.launcher.adapter.system

import android.content.Context
import android.content.Intent
import android.provider.Settings
import app.evenstar.domain.common.ExternalActions

class IntentExternalActions(private val context: Context) : ExternalActions {
    override fun openDigitalWellbeing() {
        val wellbeing = WELLBEING_SCREENS
            .map { (pkg, activity) -> Intent().setClassName(pkg, activity) }
            // Intent.resolveActivity renverrait le composant explicite sans vérifier qu'il existe.
            .firstOrNull { context.packageManager.resolveActivity(it, 0) != null }
        start(wellbeing ?: Intent(Settings.ACTION_SETTINGS))
    }

    private fun start(intent: Intent) =
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))

    private companion object {
        // ponytail: écrans connus de Samsung et Google ; ajouter ici un autre constructeur au besoin.
        // Samsung : seule entrée exportée (LauncherActivity est un alias désactivé, vérifié sur S24).
        val WELLBEING_SCREENS = listOf(
            "com.samsung.android.forest" to "com.samsung.android.forest.home.DefaultActivity",
            "com.google.android.apps.wellbeing" to
                "com.google.android.apps.wellbeing.settings.TopLevelSettingsActivity"
        )
    }
}
