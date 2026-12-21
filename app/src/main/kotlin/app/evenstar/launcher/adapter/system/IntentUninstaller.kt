package app.evenstar.launcher.adapter.system

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.net.Uri
import app.evenstar.domain.apps.AppUninstaller
import app.evenstar.domain.common.AppKey

class IntentUninstaller(private val context: Context) : AppUninstaller {
    private val profiles = UserProfileMapper(context.getSystemService(LauncherApps::class.java))

    override fun requestUninstall(key: AppKey) {
        val intent = Intent(Intent.ACTION_DELETE, Uri.fromParts("package", key.packageName, null))
            .putExtra(Intent.EXTRA_USER, profiles.handleOf(key.profile))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
