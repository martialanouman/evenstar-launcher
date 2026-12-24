package app.evenstar.launcher.ui.home

import app.evenstar.domain.common.AppKey
import app.evenstar.launcher.ui.settings.SettingsPage

/** Ce qui recouvre l'accueil : une seule surcouche à la fois, le retour arrière la ferme. */
sealed interface Overlay {
    data object None : Overlay

    data object Drawer : Overlay

    /** [page] null : la liste des pages. */
    data class Settings(val page: SettingsPage? = null) : Overlay

    /** L'accueil en mode édition : croix de retrait et légende « 5 / 7 ». */
    data object ManageFavorites : Overlay

    /** Le message en aperçu sous [app] : texte entier, réponse rapide, « Ouvrir ». */
    data class Notification(val app: AppKey) : Overlay

    /** « Résumé de 18:00 » déplié. */
    data object NotificationSummary : Overlay

    /** Choix du profil de favoris, depuis la pastille. */
    data object Profiles : Overlay

    /** Liste des profils et leur modification. */
    data object ProfileManager : Overlay

    /** Export et import d'une sauvegarde. */
    data object Backup : Overlay
}
