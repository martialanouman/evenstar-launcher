package app.evenstar.domain.apps

import app.evenstar.domain.common.AppKey

enum class LaunchOrigin { FAVORITE, DOCK, DRAWER, SEARCH, NOTIFICATION, SHORTCUT }

fun interface AppLauncher {
    fun launch(key: AppKey, origin: LaunchOrigin)
}
