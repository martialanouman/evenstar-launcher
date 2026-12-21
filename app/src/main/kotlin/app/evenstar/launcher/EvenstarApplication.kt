package app.evenstar.launcher

import android.app.Application
import android.os.StrictMode
import app.evenstar.launcher.adapter.safety.CrashHandler
import app.evenstar.launcher.di.AppContainer

class EvenstarApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy
                    .Builder()
                    .detectDiskReads()
                    .detectDiskWrites()
                    .penaltyLog()
                    .build()
            )
        }
        container = AppContainer(this)
        CrashHandler.install(container.crashLoopDetector)
    }
}
