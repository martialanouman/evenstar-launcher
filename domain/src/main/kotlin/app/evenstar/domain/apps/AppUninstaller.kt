package app.evenstar.domain.apps

import app.evenstar.domain.common.AppKey

/** Ouvre la confirmation système ; la désinstallation elle-même revient par `PackageEvents`. */
fun interface AppUninstaller {
    fun requestUninstall(key: AppKey)
}
