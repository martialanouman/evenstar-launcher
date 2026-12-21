package app.evenstar.launcher.adapter.persistence.room

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.usage.LaunchEvent
import app.evenstar.domain.usage.LaunchEventStore
import app.evenstar.domain.usage.UsageScores
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomLaunchEventStore(private val dao: LaunchEventDao) : LaunchEventStore {
    override suspend fun record(e: LaunchEvent) =
        dao.insert(LaunchEventEntity(e.key.toColumns(), e.at.toEpochMilli()))

    override fun scoresSince(since: Instant): Flow<UsageScores> =
        dao.countsSince(since.toEpochMilli()).map { rows ->
            UsageScores(rows.associate { it.key.toKey() to it.count })
        }

    override fun recent(limit: Int): Flow<List<AppKey>> =
        dao.recent(limit).map { rows -> rows.map { it.toKey() } }

    override suspend fun purgeBefore(t: Instant) = dao.deleteBefore(t.toEpochMilli())

    override suspend fun deleteFor(pkg: String) = dao.deleteFor(pkg)
}
