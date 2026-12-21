package app.evenstar.launcher.adapter.system

import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherApps
import android.content.pm.LauncherApps.ShortcutQuery
import app.evenstar.domain.apps.AppShortcut
import app.evenstar.domain.apps.AppShortcuts
import app.evenstar.domain.common.AppKey
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LauncherAppsShortcuts(
    context: Context,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : AppShortcuts {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val profiles = UserProfileMapper(launcherApps)

    override suspend fun shortcutsFor(key: AppKey): List<AppShortcut> = withContext(io) {
        val user = profiles.handleOf(key.profile) ?: return@withContext emptyList()
        val query = ShortcutQuery()
            .setPackage(key.packageName)
            .setActivity(ComponentName(key.packageName, key.activityName))
            .setQueryFlags(
                ShortcutQuery.FLAG_MATCH_DYNAMIC or ShortcutQuery.FLAG_MATCH_MANIFEST or
                    ShortcutQuery.FLAG_MATCH_PINNED
            )
        // Perte du rôle d'accueil entre deux appels, ou profil verrouillé : pas de raccourcis.
        val found = runCatching { launcherApps.getShortcuts(query, user) }.getOrNull().orEmpty()
        found.filter { it.isEnabled }
            .sortedBy { it.rank }
            .map { AppShortcut(it.id, it.shortLabel.toString(), key) }
    }

    override fun start(shortcut: AppShortcut) {
        val user = profiles.handleOf(shortcut.key.profile) ?: return
        runCatching {
            launcherApps.startShortcut(shortcut.key.packageName, shortcut.id, null, null, user)
        }
    }
}
