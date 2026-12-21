package app.evenstar.launcher.ui.home

/** Ce qui recouvre l'accueil : une seule surcouche à la fois, le retour arrière la ferme. */
sealed interface Overlay {
    data object None : Overlay

    data object Drawer : Overlay

    data object Settings : Overlay

    /** L'accueil en mode édition : croix de retrait et légende « 5 / 7 ». */
    data object ManageFavorites : Overlay
}
