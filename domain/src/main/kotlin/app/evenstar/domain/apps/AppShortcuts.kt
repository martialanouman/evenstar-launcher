package app.evenstar.domain.apps

import app.evenstar.domain.common.AppKey

interface AppShortcuts {
    suspend fun shortcutsFor(key: AppKey): List<AppShortcut>

    fun start(shortcut: AppShortcut)
}
