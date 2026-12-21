package app.evenstar.domain.settings

import app.evenstar.domain.contracts.SettingsStoreContract
import app.evenstar.domain.fakes.InMemorySettingsStore

class InMemorySettingsStoreTest : SettingsStoreContract() {
    override fun newStore() = InMemorySettingsStore()
}
