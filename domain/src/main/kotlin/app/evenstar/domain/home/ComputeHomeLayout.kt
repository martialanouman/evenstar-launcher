package app.evenstar.domain.home

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.FrenchCollation
import app.evenstar.domain.favorites.Favorite
import app.evenstar.domain.usage.UsageScores

data class HomeInput(
    val installed: List<InstalledApp>,
    val favorites: List<Favorite>,
    val scores: UsageScores,
    val availableHeightDp: Float,
    val fontScale: Float
)

/** Favoris visibles (les plus utilisés qui tiennent), triés et dimensionnés. */
class ComputeHomeLayout(
    private val capacity: ComputeFavoriteCapacity,
    private val sortAndSize: SortAndSizeFavorites
) {
    operator fun invoke(input: HomeInput): HomeLayout {
        val installed = input.installed.associateBy { it.key }
        // Une app désinstallée reste favorite jusqu'au nettoyage : on l'ignore.
        val apps = input.favorites.mapNotNull { installed[it.key] }
        val visible = apps
            .sortedWith(
                compareByDescending<InstalledApp> { input.scores[it.key] }
                    .thenBy(FrenchCollation.comparator) { it.label }
            )
            .take(capacity(input.availableHeightDp, input.fontScale))
        return HomeLayout(sortAndSize(visible, input.scores), apps.size - visible.size)
    }
}
