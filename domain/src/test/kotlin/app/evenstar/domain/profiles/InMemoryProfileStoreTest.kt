package app.evenstar.domain.profiles

import app.evenstar.domain.contracts.ProfileStoreContract
import app.evenstar.domain.fakes.InMemoryProfileStore

class InMemoryProfileStoreTest : ProfileStoreContract() {
    override fun newStore(): ProfileStore = InMemoryProfileStore()
}
