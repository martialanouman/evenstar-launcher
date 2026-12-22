package app.evenstar.domain.search.keywords

import app.evenstar.domain.contracts.KeywordStoreContract
import app.evenstar.domain.fakes.InMemoryKeywordStore

class InMemoryKeywordStoreTest : KeywordStoreContract() {
    override fun newStore(): KeywordStore = InMemoryKeywordStore()
}
