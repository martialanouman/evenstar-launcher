package app.evenstar.domain.fakes

import app.evenstar.domain.settings.Settings
import app.evenstar.domain.settings.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class InMemorySettingsStore(initial: Settings = Settings()) : SettingsStore {
    private val state = MutableStateFlow(initial)
    override val settings: StateFlow<Settings> = state

    override suspend fun update(transform: (Settings) -> Settings) = state.update(transform)
}
