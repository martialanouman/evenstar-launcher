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

    /** Ligne d'aperçu de notification sous un favori, au-delà de sa ligne. */
    const val NOTIFICATION_PREVIEW_HEIGHT_DP = 32f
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

    /** Agenda : prochain événement des 24 h. */
    val AGENDA_WINDOW: Duration = Duration.ofHours(24)
    val UNDO_WINDOW: Duration = Duration.ofSeconds(5)
    val PAUSE_STEP: Duration = Duration.ofSeconds(2)
    val PAUSE_MAX: Duration = Duration.ofSeconds(30)
    val BREATH_IN: Duration = Duration.ofSeconds(4)
    val BREATH_OUT: Duration = Duration.ofSeconds(4)
    val PAUSE_DURATIONS_MIN: List<Int> = listOf(5, 10, 20)

    /** « 5 minutes de plus » sur le rappel de fin de session. */
    val PAUSE_EXTENSION: Duration = Duration.ofMinutes(5)

    /** Délais de base proposés (secondes) ; 5 par défaut. */
    val PAUSE_BASE_DELAYS_S: List<Int> = listOf(3, 5, 10)
    val PAUSE_EVENING_START: LocalTime = LocalTime.of(20, 0)
    val PAUSE_EVENING_END: LocalTime = LocalTime.of(7, 0)
    val EUR_TO_XOF: BigDecimal = BigDecimal("655.957")
    val SEARCH_DEBOUNCE: Duration = Duration.ofMillis(30)
    const val SEARCH_HISTORY_SIZE = 5

    // Calcul : au-delà, pas de résultat plutôt qu'un affichage illisible ou une pile trop profonde.
    const val CALC_MAX_LENGTH = 200
    const val CALC_MAX_DIGITS = 30
    const val CONVERSION_DECIMALS = 3
    const val CURRENCY_DECIMALS = 2
    val SUMMARY_DEFAULT_TIME: LocalTime = LocalTime.of(18, 0)

    /** Messages de la conversation gardés dans la feuille de réponse rapide. */
    const val QUICK_REPLY_MESSAGES = 5

    /** Plage proposée pour un nouveau profil de favoris (maquette « Soir »). */
    val NEW_PROFILE_START: LocalTime = LocalTime.of(18, 0)
    val NEW_PROFILE_END: LocalTime = LocalTime.of(23, 0)
    const val CRASH_LOOP_COUNT = 2
    val CRASH_LOOP_WINDOW: Duration = Duration.ofSeconds(60)
    val LIVING_WALLPAPER_TICK: Duration = Duration.ofMinutes(15)

    /** Tailles du texte proposées : petit, moyen, grand (prototype). */
    val TEXT_SCALES = listOf(0.92f, 1f, 1.1f)

    // Fond « Vivant » : nuit bleue, aube mauve, midi ambre, soir rose, une teinte toutes les 6 h.
    val LIVING_TINT_HUES = listOf(235f, 290f, 35f, 330f)
    const val LIVING_TINT_KEYFRAME_HOURS = 6
    const val LIVING_TINT_STEP_MINUTES = 15
}
