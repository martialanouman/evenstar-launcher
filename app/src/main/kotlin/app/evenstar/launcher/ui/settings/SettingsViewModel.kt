package app.evenstar.launcher.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.evenstar.domain.common.ExternalActions
import app.evenstar.domain.search.history.SetSearchHistoryEnabled
import app.evenstar.domain.search.keywords.Keyword
import app.evenstar.domain.search.keywords.KeywordStore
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
    private val externalActions: ExternalActions,
    private val keywordStore: KeywordStore,
    private val setHistoryEnabled: SetSearchHistoryEnabled
) : ViewModel() {
    /** null tant que les réglages ne sont pas lus : l'écran attend plutôt que de clignoter. */
    val settings: StateFlow<Settings?> =
        store.settings.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun onTheme(theme: ThemeMode) = update { it.copy(theme = theme) }

    fun onAccent(accent: Accent) = update { it.copy(accent = accent) }

    fun onWallpaper(wallpaper: WallpaperMode) = update { it.copy(wallpaper = wallpaper) }

    fun onTextScale(scale: Float) = update { it.copy(textScale = scale) }

    fun onDockEnabled(enabled: Boolean) = update { it.copy(dockEnabled = enabled) }

    val keywords: StateFlow<List<Keyword>> =
        keywordStore.keywords.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun onHistoryEnabled(enabled: Boolean) {
        viewModelScope.launch { setHistoryEnabled(enabled) }
    }

    /** false si la saisie est invalide : rien n'est enregistré. */
    fun onAddKeyword(keyword: String, template: String, label: String): Boolean {
        val valid = Keyword.of(keyword, template, label) ?: return false
        viewModelScope.launch { keywordStore.save(valid) }
        return true
    }

    fun onDeleteKeyword(keyword: String) {
        viewModelScope.launch { keywordStore.delete(keyword) }
    }

    fun onOpenWellbeing() = externalActions.openDigitalWellbeing()

    private fun update(transform: (Settings) -> Settings) {
        viewModelScope.launch { store.update(transform) }
    }
}
