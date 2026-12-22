package app.evenstar.domain.search.history

import app.evenstar.domain.common.Clock
import app.evenstar.domain.settings.SettingsStore
import kotlinx.coroutines.flow.first

/** Garde la saisie d'une recherche validée, si l'historique est activé. */
class RecordSearch(
    private val store: SearchHistoryStore,
    private val settings: SettingsStore,
    private val clock: Clock
) {
    suspend operator fun invoke(query: String) {
        val text = query.trim()
        if (text.isEmpty() || !settings.settings.first().historyEnabled) return
        store.record(text, clock.now())
    }
}
