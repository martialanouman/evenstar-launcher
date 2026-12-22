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
import app.evenstar.domain.favorites.AddFavorite
import app.evenstar.domain.favorites.FavoriteStore
import app.evenstar.domain.favorites.RemoveFavorite
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import app.evenstar.domain.usage.LaunchEventStore
import app.evenstar.launcher.ui.WhileUiSubscribed
import app.evenstar.launcher.ui.pause.PauseRequester
import app.evenstar.launcher.ui.pause.orPause
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DrawerUiState(val content: DrawerContent, val favorites: Set<AppKey> = emptySet())

class DrawerViewModel(
    catalog: AppCatalog,
    events: LaunchEventStore,
    favoriteStore: FavoriteStore,
    private val launchApp: LaunchApp,
    private val addFavorite: AddFavorite,
    private val removeFavorite: RemoveFavorite,
    private val buildSections: BuildDrawerSections,
    private val pause: PauseRequester
) : ViewModel() {
    val state: StateFlow<DrawerUiState> = combine(
        catalog.apps,
        events.recent(EvenstarRules.RECENTS_COUNT),
        favoriteStore.favorites(DEFAULT_PROFILE_ID),
        removeFavorite.pending
    ) { apps, recents, favorites, pending ->
        DrawerUiState(
            buildSections(apps, recents),
            favorites.map { it.key }.toSet() - setOfNotNull(pending)
        )
    }.stateIn(
        viewModelScope,
        WhileUiSubscribed,
        DrawerUiState(buildSections(catalog.apps.value, emptyList()))
    )

    fun onAppClick(key: AppKey) {
        viewModelScope.launch { launchApp.orPause(key, LaunchOrigin.DRAWER, pause) }
    }

    fun onToggleFavorite(key: AppKey) {
        when {
            // Retrait en attente : l'étoile vide se rallume en annulant le retrait.
            key == removeFavorite.pending.value -> removeFavorite.undo()
            key in state.value.favorites -> removeFavorite(key)
            else -> viewModelScope.launch { addFavorite(key) }
        }
    }
}
