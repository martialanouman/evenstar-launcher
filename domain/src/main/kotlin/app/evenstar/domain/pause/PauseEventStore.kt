package app.evenstar.domain.pause

import app.evenstar.domain.apps.PackageCleaner
import java.time.Instant
import kotlinx.coroutines.flow.Flow

interface PauseEventStore : PackageCleaner {
    suspend fun record(e: PauseEvent)

    /** Du plus ancien au plus récent. */
    fun eventsSince(t: Instant): Flow<List<PauseEvent>>
}
