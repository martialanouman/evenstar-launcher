package app.evenstar.launcher.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.evenstar.domain.common.Clock
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(val time: LocalTime)

class HomeViewModel(private val clock: Clock) : ViewModel() {
    val state: StateFlow<HomeUiState> = flow {
        while (true) {
            emit(currentState())
            delay(MILLIS_PER_MINUTE - clock.now().toEpochMilli() % MILLIS_PER_MINUTE)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), currentState())

    private fun currentState() =
        HomeUiState(LocalTime.ofInstant(clock.now(), clock.zone()).truncatedTo(ChronoUnit.MINUTES))

    private companion object {
        const val MILLIS_PER_MINUTE = 60_000L
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
