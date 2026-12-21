package app.evenstar.domain.home

import app.evenstar.domain.apps.InstalledApp

data class HomeLayout(
    val favorites: List<SizedFavorite>,
    val hiddenFavoriteCount: Int,
    val frequent: List<InstalledApp>,
    /** null : dock masqué. */
    val dock: List<DockApp>?
)
