package app.evenstar.domain.search.history

import app.evenstar.domain.contracts.SearchHistoryStoreContract
import app.evenstar.domain.fakes.InMemorySearchHistoryStore

class InMemorySearchHistoryStoreTest : SearchHistoryStoreContract() {
    override fun newStore(): SearchHistoryStore = InMemorySearchHistoryStore()
}
