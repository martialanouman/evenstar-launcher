package app.evenstar.domain.fakes

import app.evenstar.domain.apps.AppShortcut
import app.evenstar.domain.apps.AppShortcuts
import app.evenstar.domain.common.AppKey

class FakeAppShortcuts(private val byApp: Map<AppKey, List<AppShortcut>> = emptyMap()) :
    AppShortcuts {
    val started = mutableListOf<AppShortcut>()

    override suspend fun shortcutsFor(key: AppKey) = byApp[key].orEmpty()

    override fun start(shortcut: AppShortcut) {
        started += shortcut
    }
}
