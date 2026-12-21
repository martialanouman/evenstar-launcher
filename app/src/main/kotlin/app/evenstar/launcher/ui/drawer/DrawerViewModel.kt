package app.evenstar.launcher.ui.drawer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.evenstar.domain.apps.AppCatalog
import app.evenstar.domain.apps.LaunchApp
import app.evenstar.domain.apps.LaunchOrigin
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.drawer.BuildDrawerSections
import app.evenstar.domain.drawer.DrawerContent
import app.evenstar.domain.usage.LaunchEventStore
import app.evenstar.launcher.ui.WhileUiSubscribed
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DrawerUiState(val content: DrawerContent)

class DrawerViewModel(
    catalog: AppCatalog,
    events: LaunchEventStore,
    private val launchApp: LaunchApp,
    private val buildSections: BuildDrawerSections
) : ViewModel() {
    val state: StateFlow<DrawerUiState> =
        combine(catalog.apps, events.recent(EvenstarRules.RECENTS_COUNT)) { apps, recents ->
            DrawerUiState(buildSections(apps, recents))
        }.stateIn(
            viewModelScope,
            WhileUiSubscribed,
            DrawerUiState(buildSections(catalog.apps.value, emptyList()))
        )

    fun onAppClick(key: AppKey) {
        viewModelScope.launch { launchApp(key, LaunchOrigin.DRAWER) }
    }
}
