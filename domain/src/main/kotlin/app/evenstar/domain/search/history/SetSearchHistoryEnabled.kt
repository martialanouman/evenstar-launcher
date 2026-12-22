package app.evenstar.domain.search.history

import app.evenstar.domain.settings.SettingsStore

/** Désactiver l'historique l'efface aussi. */
class SetSearchHistoryEnabled(
    private val settings: SettingsStore,
    private val store: SearchHistoryStore
) {
    suspend operator fun invoke(enabled: Boolean) {
        settings.update { it.copy(historyEnabled = enabled) }
        if (!enabled) store.clear()
    }
}
