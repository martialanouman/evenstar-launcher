package app.evenstar.launcher.ui.pause

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.evenstar.domain.apps.AppCatalog
import app.evenstar.domain.apps.LaunchApp
import app.evenstar.domain.apps.LaunchOrigin
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.pause.CompletePause
import app.evenstar.domain.pause.PauseCounters
import app.evenstar.domain.pause.PauseOutcome
import java.time.Duration
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PauseStep { BREATHE, INTENTION }

data class PauseUiState(
    val key: AppKey,
    val origin: LaunchOrigin,
    val label: String,
    val totalSeconds: Int,
    val remainingSeconds: Int,
    /** 1 pour la première ouverture du jour. */
    val openingNumber: Int,
    val gaveUpThisWeek: Int,
    val step: PauseStep = PauseStep.BREATHE,
    val intention: String? = null,
    val durationMinutes: Int = DEFAULT_DURATION_MINUTES
) {
    private companion object {
        const val DEFAULT_DURATION_MINUTES = 10
    }
}

class PauseViewModel(
    private val catalog: AppCatalog,
    private val counters: PauseCounters,
    private val completePause: CompletePause,
    private val launchApp: LaunchApp
) : ViewModel() {
    private val _state = MutableStateFlow<PauseUiState?>(null)

    /** null : pas de pause en cours. */
    val state: StateFlow<PauseUiState?> = _state.asStateFlow()
    private var countdown: Job? = null

    fun onPauseRequired(key: AppKey, origin: LaunchOrigin, wait: Duration) {
        countdown?.cancel()
        countdown = viewModelScope.launch {
            val label = catalog.apps.value.find { it.key == key }?.label ?: key.packageName
            val counts = counters().first()
            val total = wait.seconds.toInt()
            _state.value = PauseUiState(
                key,
                origin,
                label,
                total,
                total,
                counts.openedToday(key) + 1,
                counts.gaveUpThisWeek
            )
            for (left in total - 1 downTo 0) {
                delay(SECOND_MILLIS)
                _state.update { it?.copy(remainingSeconds = left) }
            }
        }
    }

    fun onContinue() = _state.update {
        if (it?.remainingSeconds == 0) it.copy(step = PauseStep.INTENTION) else it
    }

    fun onIntention(intention: String) = _state.update { it?.copy(intention = intention) }

    fun onDuration(minutes: Int) = _state.update { it?.copy(durationMinutes = minutes) }

    fun onOpen() {
        val pause = _state.value ?: return
        val intention = pause.intention ?: return
        _state.value = null
        viewModelScope.launch {
            completePause(pause.key, PauseOutcome.OPENED, intention, pause.durationMinutes)
            // La session vient de commencer : la barrière laisse passer.
            launchApp(pause.key, pause.origin)
        }
    }

    fun onGiveUp() {
        val pause = _state.value ?: return
        countdown?.cancel()
        _state.value = null
        viewModelScope.launch { completePause(pause.key, PauseOutcome.GAVE_UP, null, null) }
    }

    private companion object {
        const val SECOND_MILLIS = 1_000L
    }
}
