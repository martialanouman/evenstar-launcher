package app.evenstar.domain.fakes

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.usage.LaunchEvent
import app.evenstar.domain.usage.LaunchEventStore
import app.evenstar.domain.usage.UsageScores
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class InMemoryLaunchEventStore : LaunchEventStore {
    val events = MutableStateFlow<List<LaunchEvent>>(emptyList())

    override suspend fun record(e: LaunchEvent) = events.update { it + e }

    override fun scoresSince(since: Instant): Flow<UsageScores> = events.map { all ->
        UsageScores(all.filter { it.at >= since }.groupingBy { it.key }.eachCount())
    }

    override fun recent(limit: Int): Flow<List<AppKey>> = events.map { all ->
        all.sortedByDescending { it.at }.map { it.key }.distinct().take(limit)
    }

    override suspend fun purgeBefore(t: Instant) = events.update { all ->
        all.filter { it.at >= t }
    }

    override suspend fun deleteFor(pkg: String) =
        events.update { all -> all.filterNot { it.key.packageName == pkg } }
}
