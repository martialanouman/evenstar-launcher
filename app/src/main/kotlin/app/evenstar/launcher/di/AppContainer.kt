package app.evenstar.launcher.di

import android.content.Context
import app.evenstar.domain.apps.AppCatalog
import app.evenstar.domain.apps.AppLauncher
import app.evenstar.domain.common.Clock
import app.evenstar.domain.drawer.BuildDrawerSections
import app.evenstar.domain.safety.CrashLoopDetector
import app.evenstar.launcher.adapter.safety.SharedPrefsCrashLog
import app.evenstar.launcher.adapter.system.LauncherAppsCatalog
import app.evenstar.launcher.adapter.system.LauncherAppsLauncher
import app.evenstar.launcher.adapter.system.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Racine de composition : seul endroit qui connaît les classes concrètes. */
class AppContainer(context: Context) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val clock: Clock = SystemClock()
    val appCatalog: AppCatalog = LauncherAppsCatalog(context, appScope)
    val appLauncher: AppLauncher = LauncherAppsLauncher(context)
    val buildDrawerSections = BuildDrawerSections()
    val crashLoopDetector = CrashLoopDetector(SharedPrefsCrashLog(context), clock)
}
