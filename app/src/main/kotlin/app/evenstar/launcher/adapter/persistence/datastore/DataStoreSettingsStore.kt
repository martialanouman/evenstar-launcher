package app.evenstar.launcher.adapter.persistence.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import app.evenstar.domain.settings.Settings
import app.evenstar.domain.settings.SettingsStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStoreSettingsStore(private val store: DataStore<Preferences>) : SettingsStore {
    override val settings: Flow<Settings> = store.data.map { it.toSettings() }

    override suspend fun update(transform: (Settings) -> Settings) {
        store.updateData { prefs ->
            val next = transform(prefs.toSettings())
            prefs.toMutablePreferences().apply {
                set(THEME, next.theme.name)
                set(ACCENT, next.accent.name)
                set(WALLPAPER, next.wallpaper.name)
                set(TEXT_SCALE, next.textScale)
                set(DOCK_ENABLED, next.dockEnabled)
                set(HISTORY_ENABLED, next.historyEnabled)
                set(CONTACTS_OPT_IN, next.contactsOptIn)
                set(SYSTEM_SETTINGS_OPT_IN, next.systemSettingsOptIn)
                set(PAUSE_BASE_DELAY, next.pauseBaseDelaySeconds)
                set(PAUSE_SCHEDULE, next.pauseSchedule.name)
                set(NOTIFICATION_PREVIEWS, next.notificationPreviews)
            }
        }
    }

    private fun Preferences.toSettings(): Settings {
        val defaults = Settings()
        return Settings(
            theme = enumOr(this[THEME], defaults.theme),
            accent = enumOr(this[ACCENT], defaults.accent),
            wallpaper = enumOr(this[WALLPAPER], defaults.wallpaper),
            textScale = this[TEXT_SCALE] ?: defaults.textScale,
            dockEnabled = this[DOCK_ENABLED] ?: defaults.dockEnabled,
            historyEnabled = this[HISTORY_ENABLED] ?: defaults.historyEnabled,
            contactsOptIn = this[CONTACTS_OPT_IN] ?: defaults.contactsOptIn,
            systemSettingsOptIn = this[SYSTEM_SETTINGS_OPT_IN] ?: defaults.systemSettingsOptIn,
            pauseBaseDelaySeconds = this[PAUSE_BASE_DELAY] ?: defaults.pauseBaseDelaySeconds,
            pauseSchedule = enumOr(this[PAUSE_SCHEDULE], defaults.pauseSchedule),
            notificationPreviews = this[NOTIFICATION_PREVIEWS] ?: defaults.notificationPreviews
        )
    }

    // Valeur inconnue (version plus récente puis retour arrière) : défaut plutôt qu'un plantage.
    private inline fun <reified E : Enum<E>> enumOr(name: String?, default: E): E =
        enumValues<E>().find { it.name == name } ?: default

    private companion object {
        val THEME = stringPreferencesKey("theme")
        val ACCENT = stringPreferencesKey("accent")
        val WALLPAPER = stringPreferencesKey("wallpaper")
        val TEXT_SCALE = floatPreferencesKey("text_scale")
        val DOCK_ENABLED = booleanPreferencesKey("dock_enabled")
        val HISTORY_ENABLED = booleanPreferencesKey("history_enabled")
        val CONTACTS_OPT_IN = booleanPreferencesKey("contacts_opt_in")
        val SYSTEM_SETTINGS_OPT_IN = booleanPreferencesKey("system_settings_opt_in")
        val PAUSE_BASE_DELAY = intPreferencesKey("pause_base_delay_s")
        val PAUSE_SCHEDULE = stringPreferencesKey("pause_schedule")
        val NOTIFICATION_PREVIEWS = booleanPreferencesKey("notification_previews")
    }
}
