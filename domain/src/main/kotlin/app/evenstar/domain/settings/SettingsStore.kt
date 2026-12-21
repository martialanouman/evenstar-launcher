package app.evenstar.domain.settings

import kotlinx.coroutines.flow.Flow

interface SettingsStore {
    val settings: Flow<Settings>

    /** Lecture et écriture atomiques : deux mises à jour simultanées gardent leurs deux effets. */
    suspend fun update(transform: (Settings) -> Settings)
}
