package app.evenstar.domain.home

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.common.FrenchCollation
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.favorites.Favorite
import app.evenstar.domain.usage.UsageScores

data class HomeInput(
    val installed: List<InstalledApp>,
    val favorites: List<Favorite>,
    val scores: UsageScores,
    /** Hauteur sous l'heure : favoris, fréquentes, « Toutes les apps » et dock. */
    val availableHeightDp: Float,
    val fontScale: Float,
    val dockPackages: Map<DockRole, String> = emptyMap(),
    val dockEnabled: Boolean = true,
    /** Aperçus de notifications affichés sous des favoris. */
    val previewRows: Int = 0
)

/** Favoris visibles (les plus utilisés qui tiennent), dock et apps fréquentes. */
class ComputeHomeLayout(
    private val capacity: ComputeFavoriteCapacity,
    private val sortAndSize: SortAndSizeFavorites,
    private val dockSelection: DockSelection = DockSelection(),
    private val frequentSelection: FrequentSelection = FrequentSelection()
) {
    operator fun invoke(input: HomeInput): HomeLayout {
        val installed = input.installed.associateBy { it.key }
        val favoritesHeight = input.availableHeightDp - EvenstarRules.FREQUENT_ROW_HEIGHT_DP -
            EvenstarRules.ALL_APPS_ROW_HEIGHT_DP -
            input.previewRows * EvenstarRules.NOTIFICATION_PREVIEW_HEIGHT_DP
        val withDock = capacity(favoritesHeight - EvenstarRules.DOCK_ROW_HEIGHT_DP, input.fontScale)
        val dock = dockSelection(dockApps(input), withDock, input.dockEnabled)
        // Une app désinstallée reste favorite jusqu'au nettoyage : on l'ignore.
        val apps = input.favorites.mapNotNull { installed[it.key] }
        val visible = apps
            .sortedWith(
                compareByDescending<InstalledApp> { input.scores[it.key] }
                    .thenBy(FrenchCollation.comparator) { it.label }
            )
            .take(if (dock != null) withDock else capacity(favoritesHeight, input.fontScale))
        val frequent = frequentSelection(
            input.installed,
            input.favorites.map { it.key }.toSet(),
            dock.orEmpty().map { it.app.key }.toSet(),
            input.scores
        )
        return HomeLayout(
            sortAndSize(visible, input.scores),
            apps.size - visible.size,
            frequent,
            dock
        )
    }

    /** Apps par défaut du profil personnel, dans l'ordre des rôles. */
    private fun dockApps(input: HomeInput): List<DockApp> = DockRole.entries.mapNotNull { role ->
        input.dockPackages[role]?.let { pkg ->
            input.installed
                .firstOrNull {
                    it.key.packageName == pkg &&
                        it.key.profile == UserProfileKind.PERSONAL
                }
                ?.let { DockApp(role, it) }
        }
    }
}
