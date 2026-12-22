package app.evenstar.domain.fakes

import app.evenstar.domain.search.keywords.Keyword
import app.evenstar.domain.search.keywords.KeywordStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class InMemoryKeywordStore(initial: List<Keyword> = emptyList()) : KeywordStore {
    override val keywords = MutableStateFlow(initial)

    override suspend fun save(keyword: Keyword) =
        keywords.update { all -> all.filterNot { it.keyword == keyword.keyword } + keyword }

    override suspend fun delete(keyword: String) =
        keywords.update { all -> all.filterNot { it.keyword == keyword } }
}
