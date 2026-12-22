package app.evenstar.launcher.adapter.system

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.annotation.StringRes
import app.evenstar.domain.search.settings.SystemSettingEntry
import app.evenstar.domain.search.settings.SystemSettingsCatalog
import app.evenstar.launcher.R

/**
 * Écrans des réglages Android, par leur action publique. Les mots-clés servent seulement à la
 * recherche ; un écran absent sur l'appareil ouvre l'accueil des réglages.
 */
class AndroidSettingsCatalog(private val context: Context) : SystemSettingsCatalog {
    override fun entries() = SCREENS.map { (action, label, keywords) ->
        SystemSettingEntry(action, context.getString(label), keywords.split(", "))
    }

    private data class Screen(
        val action: String,
        @StringRes val label: Int,
        /** Séparés par « , ». */
        val keywords: String
    )

    private companion object {
        val SCREENS = listOf(
            Screen(
                Settings.ACTION_WIFI_SETTINGS,
                R.string.system_setting_wifi,
                "wifi, internet, réseau"
            ),
            Screen(
                Settings.ACTION_BLUETOOTH_SETTINGS,
                R.string.system_setting_bluetooth,
                "écouteurs, casque, enceinte, appairer"
            ),
            Screen(
                Settings.ACTION_AIRPLANE_MODE_SETTINGS,
                R.string.system_setting_airplane,
                "avion, vol"
            ),
            Screen(
                Settings.ACTION_DATA_ROAMING_SETTINGS,
                R.string.system_setting_mobile_data,
                "4g, 5g, réseau mobile, itinérance, roaming"
            ),
            Screen(
                Settings.ACTION_WIRELESS_SETTINGS,
                R.string.system_setting_connections,
                "réseau, sans fil, partage de connexion, point d'accès"
            ),
            Screen(
                Settings.ACTION_DATA_USAGE_SETTINGS,
                R.string.system_setting_data_usage,
                "data, forfait, données"
            ),
            Screen(
                Settings.ACTION_NFC_SETTINGS,
                R.string.system_setting_nfc,
                "sans contact"
            ),
            Screen(
                Settings.ACTION_NFC_PAYMENT_SETTINGS,
                R.string.system_setting_nfc_payment,
                "paiement, nfc, carte"
            ),
            Screen(
                Settings.ACTION_VPN_SETTINGS,
                R.string.system_setting_vpn,
                "réseau privé"
            ),
            Screen(
                Settings.ACTION_NETWORK_OPERATOR_SETTINGS,
                R.string.system_setting_operator,
                "sim, réseau mobile, carte sim"
            ),
            Screen(
                Settings.ACTION_APN_SETTINGS,
                R.string.system_setting_apn,
                "apn, internet mobile"
            ),
            Screen(
                Settings.ACTION_CAST_SETTINGS,
                R.string.system_setting_cast,
                "cast, chromecast, smart view, télé"
            ),
            Screen(
                Settings.ACTION_DISPLAY_SETTINGS,
                R.string.system_setting_display,
                "luminosité, écran, police, mise en veille, mode sombre"
            ),
            Screen(
                Settings.ACTION_NIGHT_DISPLAY_SETTINGS,
                R.string.system_setting_night_light,
                "lumière bleue, filtre, nuit"
            ),
            Screen(
                Settings.ACTION_SOUND_SETTINGS,
                R.string.system_setting_sound,
                "son, volume, sonnerie, vibreur"
            ),
            Screen(
                Settings.ACTION_ZEN_MODE_PRIORITY_SETTINGS,
                R.string.system_setting_do_not_disturb,
                "silence, dnd, muet"
            ),
            Screen(
                Settings.ACTION_ALL_APPS_NOTIFICATION_SETTINGS,
                R.string.system_setting_notifications,
                "alertes, badges"
            ),
            Screen(
                Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS,
                R.string.system_setting_notification_access,
                "notifications"
            ),
            Screen(
                Intent.ACTION_POWER_USAGE_SUMMARY,
                R.string.system_setting_battery,
                "autonomie, charge, consommation"
            ),
            Screen(
                Settings.ACTION_BATTERY_SAVER_SETTINGS,
                R.string.system_setting_battery_saver,
                "batterie, autonomie"
            ),
            Screen(
                Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS,
                R.string.system_setting_battery_optimization,
                "batterie, arrière-plan"
            ),
            Screen(
                Settings.ACTION_INTERNAL_STORAGE_SETTINGS,
                R.string.system_setting_storage,
                "mémoire, espace, place"
            ),
            Screen(
                Settings.ACTION_LOCATION_SOURCE_SETTINGS,
                R.string.system_setting_location,
                "gps, position"
            ),
            Screen(
                Settings.ACTION_SECURITY_SETTINGS,
                R.string.system_setting_security,
                "verrouillage, empreinte, code, mot de passe, visage"
            ),
            Screen(
                Settings.ACTION_PRIVACY_SETTINGS,
                R.string.system_setting_privacy,
                "autorisations, permissions"
            ),
            Screen(
                Settings.ACTION_APPLICATION_SETTINGS,
                R.string.system_setting_apps,
                "apps"
            ),
            Screen(
                Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
                R.string.system_setting_default_apps,
                "navigateur, sms, téléphone"
            ),
            Screen(
                Settings.ACTION_HOME_SETTINGS,
                R.string.system_setting_home_app,
                "launcher, accueil"
            ),
            Screen(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                R.string.system_setting_unknown_sources,
                "apk, sources inconnues"
            ),
            Screen(
                Settings.ACTION_USAGE_ACCESS_SETTINGS,
                R.string.system_setting_usage_access,
                "utilisation"
            ),
            Screen(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                R.string.system_setting_overlay,
                "afficher par-dessus, bulle"
            ),
            Screen(
                Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION,
                R.string.system_setting_all_files,
                "fichiers"
            ),
            Screen(
                Settings.ACTION_LOCALE_SETTINGS,
                R.string.system_setting_language,
                "français, anglais, langues"
            ),
            Screen(
                Settings.ACTION_INPUT_METHOD_SETTINGS,
                R.string.system_setting_keyboard,
                "saisie, correcteur"
            ),
            Screen(
                Settings.ACTION_HARD_KEYBOARD_SETTINGS,
                R.string.system_setting_physical_keyboard,
                "clavier"
            ),
            Screen(
                Settings.ACTION_VOICE_INPUT_SETTINGS,
                R.string.system_setting_voice_input,
                "dictée, voix"
            ),
            Screen(
                Settings.ACTION_USER_DICTIONARY_SETTINGS,
                R.string.system_setting_dictionary,
                "mots, clavier"
            ),
            Screen(
                Settings.ACTION_DATE_SETTINGS,
                R.string.system_setting_date_time,
                "heure, fuseau horaire"
            ),
            Screen(
                Settings.ACTION_ACCESSIBILITY_SETTINGS,
                R.string.system_setting_accessibility,
                "talkback, malvoyant, agrandissement"
            ),
            Screen(
                Settings.ACTION_CAPTIONING_SETTINGS,
                R.string.system_setting_captions,
                "légendes"
            ),
            Screen(
                Settings.ACTION_SYNC_SETTINGS,
                R.string.system_setting_accounts,
                "compte, synchronisation, google"
            ),
            Screen(
                Settings.ACTION_PRINT_SETTINGS,
                R.string.system_setting_printing,
                "imprimante"
            ),
            Screen(
                Settings.ACTION_DEVICE_INFO_SETTINGS,
                R.string.system_setting_about,
                "version, android, modèle"
            ),
            Screen(
                Settings.ACTION_SETTINGS,
                R.string.system_setting_all,
                "réglages"
            )
        )
    }
}
