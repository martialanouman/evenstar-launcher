package app.evenstar.launcher.adapter.persistence.room

import app.evenstar.domain.search.history.SearchHistoryStore
import app.evenstar.domain.search.keywords.Keyword
import app.evenstar.domain.search.keywords.KeywordStore
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomKeywordStore(private val dao: SearchDao) : KeywordStore {
    override val keywords: Flow<List<Keyword>> = dao.keywords().map { rows ->
        rows.map { Keyword(it.keyword, it.template, it.label) }
    }

    override suspend fun save(keyword: Keyword) =
        dao.saveKeyword(KeywordEntity(keyword.keyword, keyword.template, keyword.label))

    override suspend fun delete(keyword: String) = dao.deleteKeyword(keyword)
}

class RoomSearchHistoryStore(private val dao: SearchDao) : SearchHistoryStore {
    override suspend fun record(text: String, at: Instant) = dao.record(text, at.toEpochMilli())

    override suspend fun recent(limit: Int): List<String> = dao.recent(limit)

    override suspend fun clear() = dao.clearHistory()
}
