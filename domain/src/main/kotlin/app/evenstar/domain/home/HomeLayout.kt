package app.evenstar.domain.home

data class HomeLayout(
    val favorites: List<SizedFavorite>,
    val hiddenFavoriteCount: Int,
    /** null : dock masqué. */
    val dock: List<DockApp>?
)
