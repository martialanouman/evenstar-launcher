package app.evenstar.launcher.ui.home

import app.evenstar.launcher.ui.settings.SettingsPage

/** Ce qui recouvre l'accueil : une seule surcouche à la fois, le retour arrière la ferme. */
sealed interface Overlay {
    data object None : Overlay

    data object Drawer : Overlay

    /** [page] null : la liste des pages. */
    data class Settings(val page: SettingsPage? = null) : Overlay

    /** L'accueil en mode édition : croix de retrait et légende « 5 / 7 ». */
    data object ManageFavorites : Overlay
}
