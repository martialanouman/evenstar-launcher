package app.evenstar.launcher.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.evenstar.domain.apps.AppCatalog
import app.evenstar.domain.apps.HomeRole
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.favorites.AddFavorite
import app.evenstar.domain.settings.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Les 4 écrans des maquettes ; ROLE_REFUSED remplace HOME_ROLE quand Android a dit non. */
enum class OnboardingStep { WELCOME, HOME_ROLE, ROLE_REFUSED, FAVORITES, READY }

data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.WELCOME,
    val apps: List<InstalledApp> = emptyList(),
    /** Dans l'ordre où on les a choisis. */
    val selected: List<AppKey> = emptyList(),
    val capacity: Int = EvenstarRules.FAVORITES_MAX
)

class OnboardingViewModel(
    private val settings: SettingsStore,
    catalog: AppCatalog,
    private val addFavorite: AddFavorite,
    private val homeRole: HomeRole
) : ViewModel() {
    private val step = MutableStateFlow(OnboardingStep.WELCOME)
    private val selected = MutableStateFlow(emptyList<AppKey>())

    val state: StateFlow<OnboardingUiState> =
        combine(step, catalog.apps, selected) { step, apps, selected ->
            OnboardingUiState(step, apps.sortedBy { it.label.lowercase() }, selected)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, OnboardingUiState())

    fun onNext() {
        step.value = when (step.value) {
            OnboardingStep.WELCOME -> afterRole(ifRefused = OnboardingStep.HOME_ROLE)
            OnboardingStep.HOME_ROLE, OnboardingStep.ROLE_REFUSED -> OnboardingStep.FAVORITES
            OnboardingStep.FAVORITES, OnboardingStep.READY -> step.value
        }
    }

    /** Retour de la demande de rôle d'Android. */
    fun onRoleResult() {
        step.value = afterRole(ifRefused = OnboardingStep.ROLE_REFUSED)
    }

    /** Retour des réglages d'Android, où l'on a pu choisir Evenstar. */
    fun onResume() {
        if (step.value == OnboardingStep.ROLE_REFUSED) onRoleResult()
    }

    fun onToggle(key: AppKey) = selected.update { picked ->
        when {
            key in picked -> picked - key
            picked.size < EvenstarRules.FAVORITES_MAX -> picked + key
            else -> picked
        }
    }

    fun onFavoritesDone() {
        viewModelScope.launch {
            selected.value.forEach { addFavorite(it) }
            step.value = OnboardingStep.READY
        }
    }

    fun onSkipFavorites() {
        step.value = OnboardingStep.READY
    }

    fun onFinish() {
        viewModelScope.launch { settings.update { it.copy(onboardingDone = true) } }
    }

    private fun afterRole(ifRefused: OnboardingStep) =
        if (homeRole.isDefaultHome()) OnboardingStep.FAVORITES else ifRefused
}
