package app.evenstar.launcher.adapter.system

import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherApps
import app.evenstar.domain.apps.AppInfoOpener
import app.evenstar.domain.common.AppKey

class LauncherAppsInfoOpener(context: Context) : AppInfoOpener {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val profiles = UserProfileMapper(launcherApps)

    override fun open(key: AppKey) {
        val user = profiles.handleOf(key.profile) ?: return
        launcherApps.startAppDetailsActivity(
            ComponentName(key.packageName, key.activityName),
            user,
            null,
            null
        )
    }
}
