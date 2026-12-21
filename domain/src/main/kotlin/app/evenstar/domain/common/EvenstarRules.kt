package app.evenstar.domain.common

import java.math.BigDecimal
import java.time.Duration
import java.time.LocalTime

/** Toutes les règles chiffrées de la spec (§5.2), à ajuster après les essais sur le S24 Ultra. */
object EvenstarRules {
    val USAGE_WINDOW: Duration = Duration.ofDays(30)
    const val FAVORITES_MIN = 5
    const val FAVORITES_MAX = 10
    const val FAVORITE_ROW_HEIGHT_DP = 48f
    const val FAVORITE_TEXT_MIN_SP = 20f
    const val FAVORITE_TEXT_MAX_SP = 40f
    const val DOCK_MIN_FAVORITES = 6
    const val DOCK_SIZE = 4

    // Hauteurs fixes sous les favoris (dp), retirées de la zone mesurée de l'accueil.
    const val FREQUENT_ROW_HEIGHT_DP = 58f
    const val ALL_APPS_ROW_HEIGHT_DP = 62f
    const val DOCK_ROW_HEIGHT_DP = 66f
    const val FREQUENT_COUNT = 2
    const val RECENTS_COUNT = 5
    val UNDO_WINDOW: Duration = Duration.ofSeconds(5)
    val PAUSE_STEP: Duration = Duration.ofSeconds(2)
    val PAUSE_MAX: Duration = Duration.ofSeconds(30)
    val BREATH_IN: Duration = Duration.ofSeconds(4)
    val BREATH_OUT: Duration = Duration.ofSeconds(4)
    val PAUSE_DURATIONS_MIN: List<Int> = listOf(5, 10, 20)
    val EUR_TO_XOF: BigDecimal = BigDecimal("655.957")
    val SEARCH_DEBOUNCE: Duration = Duration.ofMillis(30)
    val SUMMARY_DEFAULT_TIME: LocalTime = LocalTime.of(18, 0)
    const val CRASH_LOOP_COUNT = 2
    val CRASH_LOOP_WINDOW: Duration = Duration.ofSeconds(60)
    val LIVING_WALLPAPER_TICK: Duration = Duration.ofMinutes(15)
}
