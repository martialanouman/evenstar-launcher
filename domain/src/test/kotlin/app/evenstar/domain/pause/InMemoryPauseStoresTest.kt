package app.evenstar.domain.pause

import app.evenstar.domain.contracts.PauseEventStoreContract
import app.evenstar.domain.contracts.PauseRuleStoreContract
import app.evenstar.domain.fakes.InMemoryPauseEventStore
import app.evenstar.domain.fakes.InMemoryPauseRuleStore

class InMemoryPauseRuleStoreTest : PauseRuleStoreContract() {
    override fun newStore(): PauseRuleStore = InMemoryPauseRuleStore()
}

class InMemoryPauseEventStoreTest : PauseEventStoreContract() {
    override fun newStore(): PauseEventStore = InMemoryPauseEventStore()
}
