package app.evenstar.launcher.di

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import app.evenstar.domain.apps.AppCatalog
import app.evenstar.domain.apps.AppInfoOpener
import app.evenstar.domain.apps.AppLauncher
import app.evenstar.domain.apps.AppShortcuts
import app.evenstar.domain.apps.AppUninstaller
import app.evenstar.domain.apps.BuildLongPressMenu
import app.evenstar.domain.apps.CleanUpUninstalledApp
import app.evenstar.domain.apps.LaunchApp
import app.evenstar.domain.apps.PackageCleaner
import app.evenstar.domain.apps.PackageEvents
import app.evenstar.domain.backup.ApplyImport
import app.evenstar.domain.backup.ExportBackup
import app.evenstar.domain.backup.PlanImport
import app.evenstar.domain.calendar.CalendarSource
import app.evenstar.domain.calendar.NextEvent
import app.evenstar.domain.common.Clock
import app.evenstar.domain.common.ExternalActions
import app.evenstar.domain.drawer.BuildDrawerSections
import app.evenstar.domain.favorites.AddFavorite
import app.evenstar.domain.favorites.FavoriteStore
import app.evenstar.domain.favorites.RemoveFavorite
import app.evenstar.domain.home.ObserveHomeLayout
import app.evenstar.domain.pause.CompletePause
import app.evenstar.domain.pause.PauseCounters
import app.evenstar.domain.pause.PauseEventStore
import app.evenstar.domain.pause.PauseGate
import app.evenstar.domain.pause.PauseRuleStore
import app.evenstar.domain.pause.ShouldInterceptForeground
import app.evenstar.domain.profiles.ActiveProfile
import app.evenstar.domain.profiles.ProfileStore
import app.evenstar.domain.profiles.SaveProfile
import app.evenstar.domain.safety.CrashLoopDetector
import app.evenstar.domain.search.AppSearchProvider
import app.evenstar.domain.search.Search
import app.evenstar.domain.search.WebSearchProvider
import app.evenstar.domain.search.calc.CalcSearchProvider
import app.evenstar.domain.search.contacts.ContactSearchProvider
import app.evenstar.domain.search.contacts.ContactsSource
import app.evenstar.domain.search.convert.ConversionSearchProvider
import app.evenstar.domain.search.history.HistorySearchProvider
import app.evenstar.domain.search.history.RecordSearch
import app.evenstar.domain.search.history.SearchHistoryStore
import app.evenstar.domain.search.history.SetSearchHistoryEnabled
import app.evenstar.domain.search.keywords.KeywordSearchProvider
import app.evenstar.domain.search.keywords.KeywordStore
import app.evenstar.domain.search.settings.SystemSettingSearchProvider
import app.evenstar.domain.settings.SettingsStore
import app.evenstar.domain.usage.LaunchEventStore
import app.evenstar.domain.usage.PurgeOldLaunchEvents
import app.evenstar.launcher.adapter.backup.BackupJsonCodec
import app.evenstar.launcher.adapter.backup.SafBackupFile
import app.evenstar.launcher.adapter.notifications.ListenerNotificationFeed
import app.evenstar.launcher.adapter.pause.ActivityPauseOverlayLauncher
import app.evenstar.launcher.adapter.pause.AlarmPauseReminder
import app.evenstar.launcher.adapter.persistence.datastore.DataStoreSettingsStore
import app.evenstar.launcher.adapter.persistence.room.EvenstarDatabase
import app.evenstar.launcher.adapter.persistence.room.RoomBackupWriter
import app.evenstar.launcher.adapter.persistence.room.RoomFavoriteStore
import app.evenstar.launcher.adapter.persistence.room.RoomKeywordStore
import app.evenstar.launcher.adapter.persistence.room.RoomLaunchEventStore
import app.evenstar.launcher.adapter.persistence.room.RoomPauseEventStore
import app.evenstar.launcher.adapter.persistence.room.RoomPauseRuleStore
import app.evenstar.launcher.adapter.persistence.room.RoomProfileStore
import app.evenstar.launcher.adapter.persistence.room.RoomSearchHistoryStore
import app.evenstar.launcher.adapter.safety.SharedPrefsCrashLog
import app.evenstar.launcher.adapter.system.AndroidSettingsCatalog
import app.evenstar.launcher.adapter.system.CalendarContractSource
import app.evenstar.launcher.adapter.system.ContactsContractSource
import app.evenstar.launcher.adapter.system.DefaultDockResolver
import app.evenstar.launcher.adapter.system.IntentExternalActions
import app.evenstar.launcher.adapter.system.IntentUninstaller
import app.evenstar.launcher.adapter.system.LauncherAppsCatalog
import app.evenstar.launcher.adapter.system.LauncherAppsInfoOpener
import app.evenstar.launcher.adapter.system.LauncherAppsLauncher
import app.evenstar.launcher.adapter.system.LauncherAppsShortcuts
import app.evenstar.launcher.adapter.system.RoleManagerHomeRole
import app.evenstar.launcher.adapter.system.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Racine de composition : seul endroit qui connaît les classes concrètes. */
class AppContainer(context: Context) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val db = EvenstarDatabase.build(context)
    private val launcherAppsCatalog = LauncherAppsCatalog(context, appScope)

    val clock: Clock = SystemClock()
    val appCatalog: AppCatalog = launcherAppsCatalog
    private val packageEvents: PackageEvents = launcherAppsCatalog
    val appLauncher: AppLauncher = LauncherAppsLauncher(context)
    val launchEvents: LaunchEventStore = RoomLaunchEventStore(db.launchEventDao())
    val purgeOldLaunchEvents = PurgeOldLaunchEvents(launchEvents, clock)
    val favorites: FavoriteStore = RoomFavoriteStore(db.favoriteDao())
    val settings: SettingsStore = DataStoreSettingsStore(
        PreferenceDataStoreFactory.create(
            // Fichier illisible : réglages par défaut plutôt qu'un plantage au démarrage.
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
        ) { context.preferencesDataStoreFile(SETTINGS_FILE) }
    )
    val profiles: ProfileStore = RoomProfileStore(db.profileDao())
    val activeProfile = ActiveProfile(profiles, settings, clock)
    val saveProfile = SaveProfile(profiles, favorites, clock)
    val addFavorite = AddFavorite(favorites, clock, activeProfile)

    // Portée de l'app : un retrait en attente aboutit même si l'écran disparaît.
    val removeFavorite = RemoveFavorite(favorites, activeProfile, appScope)
    val pauseRules: PauseRuleStore = RoomPauseRuleStore(db.pauseDao())
    private val pauseEvents: PauseEventStore = RoomPauseEventStore(db.pauseDao())
    private val pauseGate = PauseGate(pauseRules, pauseEvents, settings, clock)
    val launchApp =
        LaunchApp(
            appLauncher,
            launchEvents,
            pauseGate,
            clock
        )
    val pauseCounters = PauseCounters(pauseEvents, clock)
    val shouldInterceptForeground =
        ShouldInterceptForeground(pauseRules, pauseGate, context.packageName)
    val pauseOverlay = ActivityPauseOverlayLauncher(context)
    val notificationFeed = ListenerNotificationFeed(context)
    val completePause = CompletePause(pauseEvents, AlarmPauseReminder(context), clock)
    val externalActions: ExternalActions = IntentExternalActions(context)
    val observeHomeLayout = ObserveHomeLayout(
        appCatalog,
        favorites,
        launchEvents,
        clock,
        settings,
        DefaultDockResolver(context),
        activeProfile
    )
    private val cleanUpUninstalledApp =
        CleanUpUninstalledApp(
            PackageCleaner(launchEvents::deleteFor),
            favorites,
            pauseRules,
            pauseEvents
        )
    val buildDrawerSections = BuildDrawerSections()
    val keywords: KeywordStore = RoomKeywordStore(db.searchDao())
    private val searchHistory: SearchHistoryStore = RoomSearchHistoryStore(db.searchDao())
    val recordSearch = RecordSearch(searchHistory, settings, clock)
    val setSearchHistoryEnabled = SetSearchHistoryEnabled(settings, searchHistory)
    val contacts: ContactsSource = ContactsContractSource(context, Dispatchers.IO)
    val calendar: CalendarSource = CalendarContractSource(context, Dispatchers.IO, clock)
    val nextEvent = NextEvent(calendar, clock)
    val search = Search(
        listOf(
            HistorySearchProvider(searchHistory),
            KeywordSearchProvider(keywords),
            CalcSearchProvider,
            ConversionSearchProvider,
            AppSearchProvider(appCatalog),
            ContactSearchProvider(contacts, settings),
            SystemSettingSearchProvider(AndroidSettingsCatalog(context), settings),
            WebSearchProvider
        )
    )
    val appShortcuts: AppShortcuts = LauncherAppsShortcuts(context)
    val homeRole = RoleManagerHomeRole(context)
    val buildLongPressMenu =
        BuildLongPressMenu(appShortcuts, homeRole, favorites)
    val appUninstaller: AppUninstaller = IntentUninstaller(context)
    val appInfoOpener: AppInfoOpener = LauncherAppsInfoOpener(context)
    val crashLoopDetector = CrashLoopDetector(SharedPrefsCrashLog(context), clock)
    private val backupCodec = BackupJsonCodec()
    private val backupFile = SafBackupFile(context, Dispatchers.IO)
    val exportBackup = ExportBackup(
        settings,
        profiles,
        favorites,
        pauseRules,
        keywords,
        backupCodec,
        backupFile,
        clock
    )
    val planImport = PlanImport(backupFile, backupCodec, appCatalog)
    val applyImport =
        ApplyImport(RoomBackupWriter(db, profiles, favorites, pauseRules, keywords, settings))

    private companion object {
        const val SETTINGS_FILE = "settings"
    }

    init {
        appScope.launch { packageEvents.removedPackages.collect { cleanUpUninstalledApp(it) } }
    }
}
