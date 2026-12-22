package app.evenstar.domain.pause

import app.evenstar.domain.apps.PackageCleaner
import kotlinx.coroutines.flow.Flow

interface PauseRuleStore : PackageCleaner {
    val rules: Flow<List<PauseRule>>

    /** Remplace la règle de la même app. */
    suspend fun set(rule: PauseRule)
}
