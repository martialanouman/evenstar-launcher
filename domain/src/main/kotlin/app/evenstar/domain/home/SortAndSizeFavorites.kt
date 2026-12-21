package app.evenstar.domain.home

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.EvenstarRules.FAVORITE_TEXT_MAX_SP
import app.evenstar.domain.common.EvenstarRules.FAVORITE_TEXT_MIN_SP
import app.evenstar.domain.common.FrenchCollation
import app.evenstar.domain.usage.UsageScores

/** Le plus utilisé en dernier (près du pouce) et en plus grand ; égalité départagée par libellé. */
class SortAndSizeFavorites {
    operator fun invoke(apps: List<InstalledApp>, scores: UsageScores): List<SizedFavorite> {
        val maxScore = apps.maxOfOrNull { scores[it.key] } ?: 0
        return apps
            .sortedWith(
                compareBy<InstalledApp> {
                    scores[it.key]
                }.thenBy(FrenchCollation.comparator) { it.label }
            )
            .map { app ->
                val score = scores[app.key]
                val ratio = if (maxScore == 0) 0f else score.toFloat() / maxScore
                SizedFavorite(
                    app,
                    score,
                    FAVORITE_TEXT_MIN_SP + (FAVORITE_TEXT_MAX_SP - FAVORITE_TEXT_MIN_SP) * ratio
                )
            }
    }
}
