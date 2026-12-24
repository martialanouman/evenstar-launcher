package app.evenstar.launcher.adapter.system

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import app.evenstar.domain.apps.HomeRole

class RoleManagerHomeRole(context: Context) : HomeRole {
    private val roles = context.getSystemService(RoleManager::class.java)
    private val launcherApps = context.getSystemService(LauncherApps::class.java)

    override fun isDefaultHome() = roles.isRoleHeld(RoleManager.ROLE_HOME)

    override fun hasShortcutHostPermission() = launcherApps.hasShortcutHostPermission()

    /** Boîte de dialogue d'Android pour devenir l'écran d'accueil. */
    fun requestIntent(): Intent = roles.createRequestRoleIntent(RoleManager.ROLE_HOME)
}
