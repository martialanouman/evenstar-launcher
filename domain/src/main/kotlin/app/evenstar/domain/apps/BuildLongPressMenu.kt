package app.evenstar.domain.apps

import app.evenstar.domain.favorites.FavoriteStore
import kotlinx.coroutines.flow.first

data class LongPressMenu(
    val shortcuts: List<AppShortcut>,
    val isFavorite: Boolean,
    val canUninstall: Boolean
)

class BuildLongPressMenu(
    private val shortcuts: AppShortcuts,
    private val role: HomeRole,
    private val favorites: FavoriteStore
) {
    suspend operator fun invoke(app: InstalledApp, profileId: Long): LongPressMenu {
        val showShortcuts = role.isDefaultHome() && role.hasShortcutHostPermission()
        return LongPressMenu(
            shortcuts = if (showShortcuts) shortcuts.shortcutsFor(app.key) else emptyList(),
            isFavorite = favorites.favorites(profileId).first().any { it.key == app.key },
            canUninstall = !app.isSystem
        )
    }
}
