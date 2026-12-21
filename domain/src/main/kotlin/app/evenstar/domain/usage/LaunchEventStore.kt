package app.evenstar.domain.usage

import app.evenstar.domain.common.AppKey
import java.time.Instant
import kotlinx.coroutines.flow.Flow

interface LaunchEventStore {
    suspend fun record(e: LaunchEvent)

    fun scoresSince(since: Instant): Flow<UsageScores>

    /** Clés distinctes, la plus récemment ouverte d'abord. */
    fun recent(limit: Int): Flow<List<AppKey>>

    suspend fun purgeBefore(t: Instant)

    /** Toutes les ouvertures du paquet, dans tous les profils. */
    suspend fun deleteFor(pkg: String)
}
