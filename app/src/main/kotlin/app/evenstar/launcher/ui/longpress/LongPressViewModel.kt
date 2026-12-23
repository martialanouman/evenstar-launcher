package app.evenstar.launcher.ui.longpress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.evenstar.domain.apps.AppInfoOpener
import app.evenstar.domain.apps.AppShortcut
import app.evenstar.domain.apps.AppShortcuts
import app.evenstar.domain.apps.AppUninstaller
import app.evenstar.domain.apps.BuildLongPressMenu
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.apps.LongPressMenu
import app.evenstar.domain.favorites.AddFavorite
import app.evenstar.domain.favorites.RemoveFavorite
import app.evenstar.domain.profiles.ActiveProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LongPressUiState(val app: InstalledApp, val menu: LongPressMenu)

/** Menu d'appui long, commun à l'accueil et au tiroir : il s'ouvre par-dessus l'un ou l'autre. */
class LongPressViewModel(
    private val buildMenu: BuildLongPressMenu,
    private val shortcuts: AppShortcuts,
    private val addFavorite: AddFavorite,
    private val removeFavorite: RemoveFavorite,
    private val activeProfile: ActiveProfile,
    private val uninstaller: AppUninstaller,
    private val appInfo: AppInfoOpener
) : ViewModel() {
    private val _state = MutableStateFlow<LongPressUiState?>(null)
    val state: StateFlow<LongPressUiState?> = _state.asStateFlow()

    fun onLongPress(app: InstalledApp) {
        viewModelScope.launch {
            _state.value =
                LongPressUiState(app, buildMenu(app, activeProfile.id()))
        }
    }

    fun onDismiss() {
        _state.value = null
    }

    fun onShortcut(shortcut: AppShortcut) = closeThen { shortcuts.start(shortcut) }

    fun onToggleFavorite() = closeThen {
        // Le retrait passe par l'attente annulable : le bandeau « Annuler » s'affiche.
        if (it.menu.isFavorite) {
            removeFavorite(it.app.key)
        } else {
            viewModelScope.launch { addFavorite(it.app.key) }
        }
    }

    fun onAppInfo() = closeThen { appInfo.open(it.app.key) }

    fun onUninstall() = closeThen { uninstaller.requestUninstall(it.app.key) }

    private fun closeThen(action: (LongPressUiState) -> Unit) {
        val current = _state.value ?: return
        _state.value = null
        action(current)
    }
}
