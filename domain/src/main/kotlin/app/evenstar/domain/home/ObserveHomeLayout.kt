package app.evenstar.domain.home

import app.evenstar.domain.apps.AppCatalog
import app.evenstar.domain.common.Clock
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.favorites.FavoriteStore
import app.evenstar.domain.profiles.ActiveProfile
import app.evenstar.domain.settings.SettingsStore
import app.evenstar.domain.usage.LaunchEventStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveHomeLayout(
    private val catalog: AppCatalog,
    private val favorites: FavoriteStore,
    private val events: LaunchEventStore,
    private val clock: Clock,
    private val settings: SettingsStore,
    private val defaultDock: DefaultDockApps,
    private val active: ActiveProfile
) {
    private val compute = ComputeHomeLayout(ComputeFavoriteCapacity(), SortAndSizeFavorites())

    // ponytail: fenêtre d'usage fixée à l'abonnement ; elle glisse au prochain retour sur l'accueil.
    operator fun invoke(
        heightDp: Flow<Float>,
        fontScale: Flow<Float>,
        previewRows: Flow<Int> = flowOf(0)
    ): Flow<HomeLayout> = combine(
        // Apps par défaut relues quand les apps installées changent (nouveau navigateur…).
        // ponytail: 4 appels PackageManager sur le fil de l'appelant, rapides et sans disque.
        catalog.apps.map { it to defaultDock.packages() },
        active.profile.flatMapLatest { favorites.favorites(it.id) },
        events.scoresSince(clock.now() - EvenstarRules.USAGE_WINDOW),
        combine(heightDp, fontScale, previewRows.distinctUntilChanged(), ::Triple),
        settings.settings.map { it.dockEnabled }.distinctUntilChanged()
    ) { (installed, dock), favs, scores, (height, scale, previews), dockEnabled ->
        compute(HomeInput(installed, favs, scores, height, scale, dock, dockEnabled, previews))
    }
}
