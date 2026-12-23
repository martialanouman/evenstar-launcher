package app.evenstar.launcher.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.evenstar.domain.apps.AppCatalog
import app.evenstar.domain.calendar.CalendarSource
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.ExternalActions
import app.evenstar.domain.common.FrenchCollation
import app.evenstar.domain.pause.PauseCounters
import app.evenstar.domain.pause.PauseRule
import app.evenstar.domain.pause.PauseRuleStore
import app.evenstar.domain.pause.PauseSchedule
import app.evenstar.domain.permissions.PermissionStatus
import app.evenstar.domain.search.contacts.ContactsSource
import app.evenstar.domain.search.history.SetSearchHistoryEnabled
import app.evenstar.domain.search.keywords.Keyword
import app.evenstar.domain.search.keywords.KeywordStore
import app.evenstar.domain.settings.Accent
import app.evenstar.domain.settings.Settings
import app.evenstar.domain.settings.SettingsStore
import app.evenstar.domain.settings.ThemeMode
import app.evenstar.domain.settings.WallpaperMode
import app.evenstar.launcher.ui.WhileUiSubscribed
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Activation des contacts : explication avant la demande Android, puis refus éventuel. */
enum class ContactsAccess { NONE, EXPLAIN, DENIED }

class SettingsViewModel(
    private val store: SettingsStore,
    private val externalActions: ExternalActions,
    private val keywordStore: KeywordStore,
    private val setHistoryEnabled: SetSearchHistoryEnabled,
    private val contacts: ContactsSource,
    private val calendar: CalendarSource,
    catalog: AppCatalog,
    private val pauseRules: PauseRuleStore,
    pauseCounters: PauseCounters
) : ViewModel() {
    private val _contactsAccess = MutableStateFlow(ContactsAccess.NONE)
    val contactsAccess: StateFlow<ContactsAccess> = _contactsAccess.asStateFlow()

    private val _calendarDenied = MutableStateFlow(false)

    /** Android a refusé l'agenda : un lien mène à ses réglages. */
    val calendarDenied: StateFlow<Boolean> = _calendarDenied.asStateFlow()

    init {
        // Autorisation retirée dans Android : l'opt-in retombe et le refus s'affiche.
        viewModelScope.launch {
            if (store.settings.first().contactsOptIn && !granted()) {
                store.update { it.copy(contactsOptIn = false) }
                _contactsAccess.value = ContactsAccess.DENIED
            }
            if (store.settings.first().calendarOptIn && !calendarGranted()) {
                store.update { it.copy(calendarOptIn = false) }
                _calendarDenied.value = true
            }
        }
    }

    /** null tant que les réglages ne sont pas lus : l'écran attend plutôt que de clignoter. */
    val settings: StateFlow<Settings?> =
        store.settings.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun onTheme(theme: ThemeMode) = update { it.copy(theme = theme) }

    fun onAccent(accent: Accent) = update { it.copy(accent = accent) }

    fun onWallpaper(wallpaper: WallpaperMode) = update { it.copy(wallpaper = wallpaper) }

    fun onTextScale(scale: Float) = update { it.copy(textScale = scale) }

    fun onDockEnabled(enabled: Boolean) = update { it.copy(dockEnabled = enabled) }

    val keywords: StateFlow<List<Keyword>> =
        keywordStore.keywords.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun onHistoryEnabled(enabled: Boolean) {
        viewModelScope.launch { setHistoryEnabled(enabled) }
    }

    /** false si la saisie est invalide : rien n'est enregistré. */
    fun onAddKeyword(keyword: String, template: String, label: String): Boolean {
        val valid = Keyword.of(keyword, template, label) ?: return false
        viewModelScope.launch { keywordStore.save(valid) }
        return true
    }

    fun onDeleteKeyword(keyword: String) {
        viewModelScope.launch { keywordStore.delete(keyword) }
    }

    fun onOpenWellbeing() = externalActions.openDigitalWellbeing()

    /** Sans autorisation, on explique d'abord ; l'écran lance ensuite la demande Android. */
    fun onContactsOptIn(enabled: Boolean) {
        if (enabled && !granted()) {
            _contactsAccess.value = ContactsAccess.EXPLAIN
            return
        }
        _contactsAccess.value = ContactsAccess.NONE
        update { it.copy(contactsOptIn = enabled) }
    }

    /** L'explication est fermée : la demande Android part, ou pas. */
    fun onContactsExplained() {
        _contactsAccess.value = ContactsAccess.NONE
    }

    fun onContactsPermission(granted: Boolean) {
        if (granted) {
            onContactsOptIn(true)
        } else {
            _contactsAccess.value = ContactsAccess.DENIED
        }
    }

    /** false : l'autorisation Android manque, l'écran la demande ; rien n'est activé. */
    fun onCalendarOptIn(enabled: Boolean): Boolean {
        if (enabled && !calendarGranted()) return false
        _calendarDenied.value = false
        update { it.copy(calendarOptIn = enabled) }
        return true
    }

    fun onCalendarPermission(granted: Boolean) {
        if (granted) onCalendarOptIn(true) else _calendarDenied.value = true
    }

    fun onOpenAppDetails() = externalActions.openAppDetails()

    fun onNotificationPreviews(enabled: Boolean) = update {
        it.copy(notificationPreviews = enabled)
    }

    fun onOpenNotificationAccess() = externalActions.openSystemSetting(
        android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
    )

    fun onOpenAccessibility() =
        externalActions.openSystemSetting(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)

    fun onSystemSettingsOptIn(enabled: Boolean) = update { it.copy(systemSettingsOptIn = enabled) }

    val pause: StateFlow<PauseSettingsState> =
        combine(catalog.apps, pauseRules.rules, pauseCounters()) { apps, rules, counts ->
            val paused = rules.filter { it.active }.map { it.key }.toSet()
            PauseSettingsState(
                apps.sortedWith(compareBy(FrenchCollation.comparator) { it.label })
                    .map { PauseAppChoice(it, it.key in paused) },
                counts.gaveUpThisWeek,
                counts.openedTodayTotal
            )
        }.stateIn(viewModelScope, WhileUiSubscribed, PauseSettingsState())

    fun onPauseApp(key: AppKey, paused: Boolean) {
        viewModelScope.launch { pauseRules.set(PauseRule(key, paused)) }
    }

    fun onPauseDelay(seconds: Int) = update { it.copy(pauseBaseDelaySeconds = seconds) }

    fun onPauseSchedule(schedule: PauseSchedule) = update { it.copy(pauseSchedule = schedule) }

    private fun granted() = contacts.permission() == PermissionStatus.GRANTED

    private fun calendarGranted() = calendar.permission() == PermissionStatus.GRANTED

    private fun update(transform: (Settings) -> Settings) {
        viewModelScope.launch { store.update(transform) }
    }
}
