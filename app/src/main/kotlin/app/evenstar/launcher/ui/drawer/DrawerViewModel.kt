package app.evenstar.launcher.ui.drawer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.evenstar.domain.apps.AppCatalog
import app.evenstar.domain.apps.AppLauncher
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.apps.LaunchOrigin
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.drawer.BuildDrawerSections
import app.evenstar.domain.drawer.DrawerContent
import app.evenstar.launcher.ui.WhileUiSubscribed
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class DrawerUiState(val content: DrawerContent)

class DrawerViewModel(
    catalog: AppCatalog,
    private val launcher: AppLauncher,
    private val buildSections: BuildDrawerSections
) : ViewModel() {
    val state: StateFlow<DrawerUiState> = catalog.apps
        .map(::uiState)
        .stateIn(viewModelScope, WhileUiSubscribed, uiState(catalog.apps.value))

    fun onAppClick(key: AppKey) = launcher.launch(key, LaunchOrigin.DRAWER)

    // Pas de récents avant que les lancements soient enregistrés (PR 4).
    private fun uiState(apps: List<InstalledApp>) = DrawerUiState(buildSections(apps, emptyList()))
}
