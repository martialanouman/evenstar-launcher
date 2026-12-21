package app.evenstar.launcher.adapter.system

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import app.evenstar.domain.apps.AppCatalog
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.apps.PackageEvents
import app.evenstar.domain.common.AppKey
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LauncherAppsCatalog(
    context: Context,
    private val scope: CoroutineScope,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : AppCatalog,
    PackageEvents {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val profiles = UserProfileMapper(launcherApps)
    private val _apps = MutableStateFlow<List<InstalledApp>>(emptyList())
    override val apps: StateFlow<List<InstalledApp>> = _apps
    private val _removedPackages = MutableSharedFlow<String>(extraBufferCapacity = REMOVED_BUFFER)
    override val removedPackages: Flow<String> = _removedPackages

    init {
        launcherApps.registerCallback(Callback(), Handler(Looper.getMainLooper()))
        reload()
    }

    private fun reload() {
        scope.launch(io) {
            _apps.value = launcherApps.profiles.flatMap { user ->
                launcherApps.getActivityList(null, user).map { info ->
                    InstalledApp(
                        AppKey(
                            info.componentName.packageName,
                            info.componentName.className,
                            profiles.kindOf(user)
                        ),
                        info.label.toString(),
                        isSystem = info.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0
                    )
                }
            }
        }
    }

    private inner class Callback : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: UserHandle) {
            _removedPackages.tryEmit(packageName)
            val kind = profiles.kindOf(user)
            _apps.update { apps ->
                apps.filterNot {
                    it.key.packageName == packageName &&
                        it.key.profile == kind
                }
            }
        }

        override fun onPackageAdded(packageName: String, user: UserHandle) = reload()

        override fun onPackageChanged(packageName: String, user: UserHandle) = reload()

        override fun onPackagesAvailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean
        ) = reload()

        override fun onPackagesUnavailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean
        ) = reload()
    }

    private companion object {
        // Désinstallations en rafale (rare) gardées le temps que le nettoyage les lise.
        const val REMOVED_BUFFER = 16
    }
}
