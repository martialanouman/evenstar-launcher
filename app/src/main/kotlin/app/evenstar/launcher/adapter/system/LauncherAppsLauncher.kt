package app.evenstar.launcher.adapter.system

import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherApps
import app.evenstar.domain.apps.AppLauncher
import app.evenstar.domain.apps.LaunchOrigin
import app.evenstar.domain.common.AppKey

class LauncherAppsLauncher(context: Context) : AppLauncher {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val profiles = UserProfileMapper(launcherApps)

    override fun launch(key: AppKey, origin: LaunchOrigin) {
        val user = profiles.handleOf(key.profile) ?: return
        launcherApps.startMainActivity(
            ComponentName(key.packageName, key.activityName),
            user,
            null,
            null
        )
    }
}
