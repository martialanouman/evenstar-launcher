package app.evenstar.launcher.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.evenstar.domain.common.ExternalActions
import app.evenstar.domain.settings.Accent
import app.evenstar.domain.settings.Settings
import app.evenstar.domain.settings.SettingsStore
import app.evenstar.domain.settings.ThemeMode
import app.evenstar.domain.settings.WallpaperMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val store: SettingsStore,
    private val externalActions: ExternalActions
) : ViewModel() {
    /** null tant que les réglages ne sont pas lus : l'écran attend plutôt que de clignoter. */
    val settings: StateFlow<Settings?> =
        store.settings.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun onTheme(theme: ThemeMode) = update { it.copy(theme = theme) }

    fun onAccent(accent: Accent) = update { it.copy(accent = accent) }

    fun onWallpaper(wallpaper: WallpaperMode) = update { it.copy(wallpaper = wallpaper) }

    fun onTextScale(scale: Float) = update { it.copy(textScale = scale) }

    fun onDockEnabled(enabled: Boolean) = update { it.copy(dockEnabled = enabled) }

    fun onOpenWellbeing() = externalActions.openDigitalWellbeing()

    private fun update(transform: (Settings) -> Settings) {
        viewModelScope.launch { store.update(transform) }
    }
}
