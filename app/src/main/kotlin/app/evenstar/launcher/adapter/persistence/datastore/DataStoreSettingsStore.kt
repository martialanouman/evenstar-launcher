package app.evenstar.launcher.adapter.persistence.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import app.evenstar.domain.profiles.ManualProfileChoice
import app.evenstar.domain.settings.Settings
import app.evenstar.domain.settings.SettingsStore
import java.time.LocalDateTime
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
                set(CALENDAR_OPT_IN, next.calendarOptIn)
                set(PAUSE_BASE_DELAY, next.pauseBaseDelaySeconds)
                set(PAUSE_SCHEDULE, next.pauseSchedule.name)
                set(NOTIFICATION_PREVIEWS, next.notificationPreviews)
                set(PROFILES_AUTOMATIC, next.profilesAutomatic)
                set(ONBOARDING_DONE, next.onboardingDone)
                val manual = next.manualProfile
                if (manual == null) {
                    remove(MANUAL_PROFILE_ID)
                    remove(MANUAL_PROFILE_SLOT)
                } else {
                    set(MANUAL_PROFILE_ID, manual.profileId)
                    set(MANUAL_PROFILE_SLOT, manual.madeInSlotStartingAt.toString())
                }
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
            calendarOptIn = this[CALENDAR_OPT_IN] ?: defaults.calendarOptIn,
            pauseBaseDelaySeconds = this[PAUSE_BASE_DELAY] ?: defaults.pauseBaseDelaySeconds,
            pauseSchedule = enumOr(this[PAUSE_SCHEDULE], defaults.pauseSchedule),
            notificationPreviews = this[NOTIFICATION_PREVIEWS] ?: defaults.notificationPreviews,
            manualProfile = manualProfile(),
            profilesAutomatic = this[PROFILES_AUTOMATIC] ?: defaults.profilesAutomatic,
            // Des réglages sans cette clé : Evenstar servait déjà avant le premier lancement.
            onboardingDone = this[ONBOARDING_DONE] ?: asMap().isNotEmpty()
        )
    }

    private fun Preferences.manualProfile(): ManualProfileChoice? {
        val id = this[MANUAL_PROFILE_ID] ?: return null
        val slot = this[MANUAL_PROFILE_SLOT] ?: return null
        return ManualProfileChoice(id, LocalDateTime.parse(slot))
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
        val CALENDAR_OPT_IN = booleanPreferencesKey("calendar_opt_in")
        val PAUSE_BASE_DELAY = intPreferencesKey("pause_base_delay_s")
        val PAUSE_SCHEDULE = stringPreferencesKey("pause_schedule")
        val NOTIFICATION_PREVIEWS = booleanPreferencesKey("notification_previews")
        val PROFILES_AUTOMATIC = booleanPreferencesKey("profiles_automatic")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val MANUAL_PROFILE_ID = longPreferencesKey("manual_profile_id")

        /** Début de la plage où le choix a été fait, en ISO-8601 local. */
        val MANUAL_PROFILE_SLOT = stringPreferencesKey("manual_profile_slot")
    }
}
