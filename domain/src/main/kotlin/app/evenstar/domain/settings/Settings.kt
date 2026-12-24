package app.evenstar.domain.settings

import app.evenstar.domain.pause.PauseSchedule
import app.evenstar.domain.profiles.ManualProfileChoice

enum class ThemeMode { SYSTEM, DARK, LIGHT }

/** Ambre, Menthe, Corail, Ciel : les 4 accents du prototype. */
enum class Accent { AMBER, MINT, CORAL, SKY }

/** SYSTEM : fond d'écran Android visible ; les autres sont dessinés par Evenstar. */
enum class WallpaperMode { SYSTEM, LIVING, PLAIN, GRADIENT, TINTED }

/**
 * Réglages de l'accueil. Les réglages des fonctions à venir (recherche, notifications, pause,
 * premier lancement) arrivent avec leur PR.
 */
data class Settings(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val accent: Accent = Accent.AMBER,
    val wallpaper: WallpaperMode = WallpaperMode.SYSTEM,
    /** Une des valeurs de `EvenstarRules.TEXT_SCALES`. */
    val textScale: Float = 1f,
    val dockEnabled: Boolean = true,
    val historyEnabled: Boolean = true,
    val contactsOptIn: Boolean = false,
    val systemSettingsOptIn: Boolean = false,
    /** Une des valeurs de `EvenstarRules.PAUSE_BASE_DELAYS_S`. */
    val pauseBaseDelaySeconds: Int = 5,
    val pauseSchedule: PauseSchedule = PauseSchedule.ALWAYS,
    /** Aperçus sous les favoris ; demande l'accès aux notifications d'Android. */
    val notificationPreviews: Boolean = false,
    /** Profil de favoris choisi par la pastille ; null : celui de l'horaire. */
    val manualProfile: ManualProfileChoice? = null,
    /** « Changer selon l'horaire » ; sinon le choix manuel tient. */
    val profilesAutomatic: Boolean = true,
    /** Ligne d'agenda sous l'heure ; demande `READ_CALENDAR`. */
    val calendarOptIn: Boolean = false,
    /** Parcours du premier lancement terminé (état de l'appareil, jamais sauvegardé). */
    val onboardingDone: Boolean = false
)
