package app.evenstar.launcher.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.evenstar.domain.apps.AppCatalog
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.apps.LaunchApp
import app.evenstar.domain.apps.LaunchOrigin
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.Clock
import app.evenstar.domain.favorites.AddFavorite
import app.evenstar.domain.favorites.RemoveFavorite
import app.evenstar.domain.home.DockApp
import app.evenstar.domain.home.HomeLayout
import app.evenstar.domain.home.ObserveHomeLayout
import app.evenstar.domain.home.SizedFavorite
import app.evenstar.domain.usage.PurgeOldLaunchEvents
import app.evenstar.launcher.ui.WhileUiSubscribed
import app.evenstar.launcher.ui.pause.PauseRequester
import app.evenstar.launcher.ui.pause.orPause
import app.evenstar.launcher.ui.settings.SettingsPage
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val time: LocalTime,
    val favorites: List<SizedFavorite> = emptyList(),
    val hiddenFavoriteCount: Int = 0,
    val frequent: List<InstalledApp> = emptyList(),
    /** null : dock masqué. */
    val dock: List<DockApp>? = null
)

class HomeViewModel(
    private val clock: Clock,
    private val purgeOldLaunchEvents: PurgeOldLaunchEvents,
    observeHomeLayout: ObserveHomeLayout,
    catalog: AppCatalog,
    private val launchApp: LaunchApp,
    private val addFavorite: AddFavorite,
    private val removeFavorite: RemoveFavorite,
    private val pause: PauseRequester
) : ViewModel() {
    private val favoritesHeightDp = MutableStateFlow(0f)
    private val fontScale = MutableStateFlow(1f)

    private val time = flow {
        while (true) {
            emit(currentTime())
            delay(MILLIS_PER_MINUTE - clock.now().toEpochMilli() % MILLIS_PER_MINUTE)
        }
    }

    val state: StateFlow<HomeUiState> = combine(
        time,
        observeHomeLayout(favoritesHeightDp, fontScale),
        removeFavorite.pending
    ) { time, layout, pending -> uiState(time, layout, pending) }
        .stateIn(viewModelScope, WhileUiSubscribed, HomeUiState(currentTime()))

    /** App dont le retrait est encore annulable. */
    val pendingRemoval: StateFlow<InstalledApp?> =
        combine(removeFavorite.pending, catalog.apps) { key, apps -> apps.find { it.key == key } }
            .stateIn(viewModelScope, WhileUiSubscribed, null)

    private val _overlay = MutableStateFlow<Overlay>(Overlay.None)
    val overlay: StateFlow<Overlay> = _overlay.asStateFlow()

    fun onOpenDrawer() {
        _overlay.value = Overlay.Drawer
    }

    fun onOpenSettings(page: SettingsPage? = null) {
        _overlay.value = Overlay.Settings(page)
    }

    fun onManageFavorites() {
        _overlay.value = Overlay.ManageFavorites
    }

    /** Retour sur l'accueil. */
    fun onResume() {
        viewModelScope.launch { purgeOldLaunchEvents() }
    }

    fun onCloseOverlay() {
        _overlay.value = Overlay.None
    }

    /** Hauteur réservée aux favoris et échelle du texte : fixent leur nombre. */
    fun onFavoritesArea(heightDp: Float, scale: Float) {
        favoritesHeightDp.value = heightDp
        fontScale.value = scale
    }

    fun onFavoriteClick(key: AppKey) = launch(key, LaunchOrigin.FAVORITE)

    fun onDockClick(key: AppKey) = launch(key, LaunchOrigin.DOCK)

    fun onFrequentClick(key: AppKey) = launch(key, LaunchOrigin.FREQUENT)

    fun onAddFavorite(key: AppKey) {
        viewModelScope.launch { addFavorite(key) }
    }

    fun onRemoveFavorite(key: AppKey) = removeFavorite(key)

    fun onUndoRemove() = removeFavorite.undo()

    private fun launch(key: AppKey, origin: LaunchOrigin) {
        viewModelScope.launch { launchApp.orPause(key, origin, pause) }
    }

    private fun uiState(time: LocalTime, layout: HomeLayout, pending: AppKey?) = HomeUiState(
        time,
        // Retiré à l'écran tout de suite ; « Annuler » le fait revenir.
        layout.favorites.filterNot { it.app.key == pending },
        layout.hiddenFavoriteCount,
        layout.frequent,
        layout.dock
    )

    private fun currentTime() =
        LocalTime.ofInstant(clock.now(), clock.zone()).truncatedTo(ChronoUnit.MINUTES)

    private companion object {
        const val MILLIS_PER_MINUTE = 60_000L
    }
}
