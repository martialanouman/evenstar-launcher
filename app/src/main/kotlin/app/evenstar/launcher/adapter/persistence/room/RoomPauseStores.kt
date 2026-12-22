package app.evenstar.launcher.adapter.persistence.room

import app.evenstar.domain.pause.PauseEvent
import app.evenstar.domain.pause.PauseEventStore
import app.evenstar.domain.pause.PauseRule
import app.evenstar.domain.pause.PauseRuleStore
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomPauseRuleStore(private val dao: PauseDao) : PauseRuleStore {
    override val rules: Flow<List<PauseRule>> =
        dao.rules().map { rows -> rows.map { PauseRule(it.key.toKey(), it.active) } }

    override suspend fun set(rule: PauseRule) =
        dao.setRule(PauseRuleEntity(rule.key.toColumns(), rule.active))

    override suspend fun removePackage(pkg: String) = dao.deleteRules(pkg)
}

class RoomPauseEventStore(private val dao: PauseDao) : PauseEventStore {
    override suspend fun record(e: PauseEvent) = dao.insertEvent(
        PauseEventEntity(
            e.key.toColumns(),
            e.at.toEpochMilli(),
            e.outcome,
            e.intention,
            e.durationMinutes
        )
    )

    override fun eventsSince(t: Instant): Flow<List<PauseEvent>> =
        dao.eventsSince(t.toEpochMilli()).map { rows ->
            rows.map {
                PauseEvent(
                    it.key.toKey(),
                    Instant.ofEpochMilli(it.at),
                    it.outcome,
                    it.intention,
                    it.durationMinutes
                )
            }
        }

    override suspend fun removePackage(pkg: String) = dao.deleteEvents(pkg)
}
