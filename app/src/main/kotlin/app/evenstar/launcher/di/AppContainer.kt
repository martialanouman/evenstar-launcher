package app.evenstar.launcher.di

import android.content.Context
import app.evenstar.domain.apps.AppCatalog
import app.evenstar.domain.apps.AppInfoOpener
import app.evenstar.domain.apps.AppLauncher
import app.evenstar.domain.apps.AppShortcuts
import app.evenstar.domain.apps.AppUninstaller
import app.evenstar.domain.apps.BuildLongPressMenu
import app.evenstar.domain.apps.CleanUpUninstalledApp
import app.evenstar.domain.apps.LaunchApp
import app.evenstar.domain.apps.PackageCleaner
import app.evenstar.domain.apps.PackageEvents
import app.evenstar.domain.common.Clock
import app.evenstar.domain.drawer.BuildDrawerSections
import app.evenstar.domain.favorites.AddFavorite
import app.evenstar.domain.favorites.FavoriteStore
import app.evenstar.domain.favorites.RemoveFavorite
import app.evenstar.domain.home.ObserveHomeLayout
import app.evenstar.domain.safety.CrashLoopDetector
import app.evenstar.domain.usage.LaunchEventStore
import app.evenstar.domain.usage.PurgeOldLaunchEvents
import app.evenstar.launcher.adapter.persistence.room.EvenstarDatabase
import app.evenstar.launcher.adapter.persistence.room.RoomFavoriteStore
import app.evenstar.launcher.adapter.persistence.room.RoomLaunchEventStore
import app.evenstar.launcher.adapter.safety.SharedPrefsCrashLog
import app.evenstar.launcher.adapter.system.DefaultDockResolver
import app.evenstar.launcher.adapter.system.IntentUninstaller
import app.evenstar.launcher.adapter.system.LauncherAppsCatalog
import app.evenstar.launcher.adapter.system.LauncherAppsInfoOpener
import app.evenstar.launcher.adapter.system.LauncherAppsLauncher
import app.evenstar.launcher.adapter.system.LauncherAppsShortcuts
import app.evenstar.launcher.adapter.system.RoleManagerHomeRole
import app.evenstar.launcher.adapter.system.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Racine de composition : seul endroit qui connaît les classes concrètes. */
class AppContainer(context: Context) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val db = EvenstarDatabase.build(context)
    private val launcherAppsCatalog = LauncherAppsCatalog(context, appScope)

    val clock: Clock = SystemClock()
    val appCatalog: AppCatalog = launcherAppsCatalog
    private val packageEvents: PackageEvents = launcherAppsCatalog
    val appLauncher: AppLauncher = LauncherAppsLauncher(context)
    val launchEvents: LaunchEventStore = RoomLaunchEventStore(db.launchEventDao())
    val launchApp = LaunchApp(appLauncher, launchEvents, clock)
    val purgeOldLaunchEvents = PurgeOldLaunchEvents(launchEvents, clock)
    val favorites: FavoriteStore = RoomFavoriteStore(db.favoriteDao())
    val addFavorite = AddFavorite(favorites, clock)

    // Portée de l'app : un retrait en attente aboutit même si l'écran disparaît.
    val removeFavorite = RemoveFavorite(favorites, appScope)
    val observeHomeLayout =
        ObserveHomeLayout(appCatalog, favorites, launchEvents, clock, DefaultDockResolver(context))
    private val cleanUpUninstalledApp =
        CleanUpUninstalledApp(PackageCleaner(launchEvents::deleteFor), favorites)
    val buildDrawerSections = BuildDrawerSections()
    val appShortcuts: AppShortcuts = LauncherAppsShortcuts(context)
    val buildLongPressMenu =
        BuildLongPressMenu(appShortcuts, RoleManagerHomeRole(context), favorites)
    val appUninstaller: AppUninstaller = IntentUninstaller(context)
    val appInfoOpener: AppInfoOpener = LauncherAppsInfoOpener(context)
    val crashLoopDetector = CrashLoopDetector(SharedPrefsCrashLog(context), clock)

    init {
        appScope.launch { packageEvents.removedPackages.collect { cleanUpUninstalledApp(it) } }
    }
}
