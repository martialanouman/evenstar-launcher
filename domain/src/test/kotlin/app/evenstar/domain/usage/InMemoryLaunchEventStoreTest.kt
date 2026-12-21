package app.evenstar.domain.usage

import app.evenstar.domain.contracts.LaunchEventStoreContract
import app.evenstar.domain.fakes.InMemoryLaunchEventStore

class InMemoryLaunchEventStoreTest : LaunchEventStoreContract() {
    override fun newStore(): LaunchEventStore = InMemoryLaunchEventStore()
}
