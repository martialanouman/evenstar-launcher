package app.evenstar.domain.fakes

import app.evenstar.domain.pause.PauseEvent
import app.evenstar.domain.pause.PauseEventStore
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class InMemoryPauseEventStore : PauseEventStore {
    val events = MutableStateFlow<List<PauseEvent>>(emptyList())

    override suspend fun record(e: PauseEvent) = events.update { it + e }

    override fun eventsSince(t: Instant): Flow<List<PauseEvent>> =
        events.map { all -> all.filter { it.at >= t }.sortedBy { it.at } }

    override suspend fun removePackage(pkg: String) =
        events.update { all -> all.filterNot { it.key.packageName == pkg } }
}
