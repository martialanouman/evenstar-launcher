package app.evenstar.launcher.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.evenstar.domain.common.Clock
import app.evenstar.domain.usage.PurgeOldLaunchEvents
import app.evenstar.launcher.ui.WhileUiSubscribed
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(val time: LocalTime)

class HomeViewModel(
    private val clock: Clock,
    private val purgeOldLaunchEvents: PurgeOldLaunchEvents
) : ViewModel() {
    val state: StateFlow<HomeUiState> = flow {
        while (true) {
            emit(currentState())
            delay(MILLIS_PER_MINUTE - clock.now().toEpochMilli() % MILLIS_PER_MINUTE)
        }
    }.stateIn(viewModelScope, WhileUiSubscribed, currentState())

    private val _overlay = MutableStateFlow<Overlay>(Overlay.None)
    val overlay: StateFlow<Overlay> = _overlay.asStateFlow()

    fun onOpenDrawer() {
        _overlay.value = Overlay.Drawer
    }

    /** Retour sur l'accueil. */
    fun onResume() {
        viewModelScope.launch { purgeOldLaunchEvents() }
    }

    fun onCloseOverlay() {
        _overlay.value = Overlay.None
    }

    private fun currentState() =
        HomeUiState(LocalTime.ofInstant(clock.now(), clock.zone()).truncatedTo(ChronoUnit.MINUTES))

    private companion object {
        const val MILLIS_PER_MINUTE = 60_000L
    }
}
