package app.evenstar.domain.home

data class HomeLayout(val favorites: List<SizedFavorite>, val hiddenFavoriteCount: Int) {
    companion object {
        val EMPTY = HomeLayout(emptyList(), 0)
    }
}
