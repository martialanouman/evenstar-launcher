package app.evenstar.domain.home

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.common.FrenchCollation
import app.evenstar.domain.usage.UsageScores

/** Les apps les plus ouvertes qui ne sont ni favorites ni dans le dock affiché. */
class FrequentSelection {
    operator fun invoke(
        installed: List<InstalledApp>,
        favorites: Set<AppKey>,
        shownDock: Set<AppKey>,
        scores: UsageScores
    ): List<InstalledApp> = installed
        .filter { it.key !in favorites && it.key !in shownDock && scores[it.key] > 0 }
        .sortedWith(
            compareByDescending<InstalledApp> { scores[it.key] }
                .thenBy(FrenchCollation.comparator) { it.label }
        )
        .take(EvenstarRules.FREQUENT_COUNT)
}
