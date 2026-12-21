package app.evenstar.domain.home

import app.evenstar.domain.apps.AppCatalog
import app.evenstar.domain.common.Clock
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.favorites.FavoriteStore
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import app.evenstar.domain.usage.LaunchEventStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn

class ObserveHomeLayout(
    private val catalog: AppCatalog,
    private val favorites: FavoriteStore,
    private val events: LaunchEventStore,
    private val clock: Clock,
    private val defaultDock: DefaultDockApps
) {
    private val compute = ComputeHomeLayout(ComputeFavoriteCapacity(), SortAndSizeFavorites())

    // ponytail: fenêtre d'usage fixée à l'abonnement ; elle glisse au prochain retour sur l'accueil.
    operator fun invoke(heightDp: Flow<Float>, fontScale: Flow<Float>): Flow<HomeLayout> = combine(
        catalog.apps,
        favorites.favorites(DEFAULT_PROFILE_ID),
        events.scoresSince(clock.now() - EvenstarRules.USAGE_WINDOW),
        heightDp,
        fontScale
    ) { installed, favs, scores, height, scale ->
        // Apps par défaut relues à chaque changement : l'utilisateur a pu changer de navigateur.
        compute(HomeInput(installed, favs, scores, height, scale, defaultDock.packages()))
    }.flowOn(Dispatchers.Default)
}
