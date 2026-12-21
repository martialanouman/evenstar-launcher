package app.evenstar.launcher.adapter.system

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.MediaStore
import android.provider.Telephony
import app.evenstar.domain.home.DefaultDockApps
import app.evenstar.domain.home.DockRole

/** App par défaut de chaque rôle ; sans défaut choisi, la première qui sait le faire. */
class DefaultDockResolver(private val context: Context) : DefaultDockApps {
    override fun packages(): Map<DockRole, String> = DockRole.entries.mapNotNull { role ->
        val pkg = when (role) {
            DockRole.PHONE -> resolve(Intent(Intent.ACTION_DIAL))
            DockRole.MESSAGES -> Telephony.Sms.getDefaultSmsPackage(context)
                ?: resolve(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")))
            DockRole.CAMERA -> resolve(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))
            DockRole.BROWSER -> resolve(Intent(Intent.ACTION_VIEW, Uri.parse("https://")))
        }
        pkg?.let { role to it }
    }.toMap()

    private fun resolve(intent: Intent): String? {
        val pm = context.packageManager
        val default = pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo?.packageName
        // Plusieurs apps sans défaut : Android renvoie son sélecteur (paquet « android »).
        return default.takeUnless { it == SYSTEM_CHOOSER }
            ?: pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
                .firstOrNull()?.activityInfo?.packageName
    }

    private companion object {
        const val SYSTEM_CHOOSER = "android"
    }
}
