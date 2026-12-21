package app.evenstar.domain.favorites

import app.evenstar.domain.contracts.FavoriteStoreContract
import app.evenstar.domain.fakes.InMemoryFavoriteStore

class InMemoryFavoriteStoreTest : FavoriteStoreContract() {
    override fun newStore(): FavoriteStore = InMemoryFavoriteStore()
}
