package app.evenstar.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.evenstar.domain.apps.LaunchOrigin
import app.evenstar.domain.settings.Settings
import app.evenstar.domain.settings.ThemeMode
import app.evenstar.domain.settings.WallpaperMode
import app.evenstar.launcher.adapter.pause.PauseReminderReceiver
import app.evenstar.launcher.ui.backup.BackupActions
import app.evenstar.launcher.ui.backup.BackupSheet
import app.evenstar.launcher.ui.backup.BackupViewModel
import app.evenstar.launcher.ui.drawer.DrawerScreen
import app.evenstar.launcher.ui.drawer.DrawerSearch
import app.evenstar.launcher.ui.drawer.DrawerViewModel
import app.evenstar.launcher.ui.home.HomeActions
import app.evenstar.launcher.ui.home.HomeScreen
import app.evenstar.launcher.ui.home.HomeViewModel
import app.evenstar.launcher.ui.home.NoticeToast
import app.evenstar.launcher.ui.home.Overlay
import app.evenstar.launcher.ui.home.ReplyStatus
import app.evenstar.launcher.ui.home.UndoToast
import app.evenstar.launcher.ui.home.wallpaperSupportsDarkText
import app.evenstar.launcher.ui.longpress.LongPressActions
import app.evenstar.launcher.ui.longpress.LongPressSheet
import app.evenstar.launcher.ui.longpress.LongPressViewModel
import app.evenstar.launcher.ui.notifications.QuickReplySheet
import app.evenstar.launcher.ui.notifications.SummarySheet
import app.evenstar.launcher.ui.onboarding.OnboardingActions
import app.evenstar.launcher.ui.onboarding.OnboardingScreen
import app.evenstar.launcher.ui.onboarding.OnboardingViewModel
import app.evenstar.launcher.ui.pause.PauseActions
import app.evenstar.launcher.ui.pause.PauseOverlay
import app.evenstar.launcher.ui.pause.PauseRequester
import app.evenstar.launcher.ui.pause.PauseViewModel
import app.evenstar.launcher.ui.profiles.ProfilesActions
import app.evenstar.launcher.ui.profiles.ProfilesScreen
import app.evenstar.launcher.ui.profiles.ProfilesSheet
import app.evenstar.launcher.ui.profiles.ProfilesViewModel
import app.evenstar.launcher.ui.safety.SafeModeScreen
import app.evenstar.launcher.ui.search.SearchViewModel
import app.evenstar.launcher.ui.settings.SettingsActions
import app.evenstar.launcher.ui.settings.SettingsSheet
import app.evenstar.launcher.ui.settings.SettingsViewModel
import app.evenstar.launcher.ui.theme.EvenstarDimens
import app.evenstar.launcher.ui.theme.EvenstarTheme
import app.evenstar.launcher.ui.wallpaper.EvenstarWallpaper
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val container get() = (application as EvenstarApplication).container

    private val homeViewModel: HomeViewModel by viewModels {
        viewModelFactory {
            initializer {
                HomeViewModel(
                    container.clock,
                    container.purgeOldLaunchEvents,
                    container.observeHomeLayout,
                    container.appCatalog,
                    container.launchApp,
                    container.removeFavorite,
                    pauseRequester,
                    container.settings,
                    container.notificationFeed,
                    container.notificationFeed,
                    container.activeProfile,
                    container.nextEvent
                )
            }
        }
    }

    private val drawerViewModel: DrawerViewModel by viewModels {
        viewModelFactory {
            initializer {
                DrawerViewModel(
                    container.appCatalog,
                    container.launchEvents,
                    container.favorites,
                    container.activeProfile,
                    container.launchApp,
                    container.addFavorite,
                    container.removeFavorite,
                    container.buildDrawerSections,
                    pauseRequester
                )
            }
        }
    }

    private val searchViewModel: SearchViewModel by viewModels {
        viewModelFactory {
            initializer {
                SearchViewModel(
                    container.search,
                    container.launchApp,
                    container.externalActions,
                    container.recordSearch,
                    pauseRequester
                )
            }
        }
    }

    private val longPressViewModel: LongPressViewModel by viewModels {
        viewModelFactory {
            initializer {
                LongPressViewModel(
                    container.buildLongPressMenu,
                    container.appShortcuts,
                    container.addFavorite,
                    container.removeFavorite,
                    container.activeProfile,
                    container.appUninstaller,
                    container.appInfoOpener
                )
            }
        }
    }

    private val settingsViewModel: SettingsViewModel by viewModels {
        viewModelFactory {
            initializer {
                SettingsViewModel(
                    container.settings,
                    container.externalActions,
                    container.keywords,
                    container.setSearchHistoryEnabled,
                    container.contacts,
                    container.calendar,
                    container.appCatalog,
                    container.pauseRules,
                    container.pauseCounters
                )
            }
        }
    }

    private val onboardingViewModel: OnboardingViewModel by viewModels {
        viewModelFactory {
            initializer {
                OnboardingViewModel(
                    container.settings,
                    container.appCatalog,
                    container.addFavorite,
                    container.homeRole
                )
            }
        }
    }

    private val roleRequest =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            onboardingViewModel.onRoleResult()
        }

    private val onboardingActions by lazy {
        OnboardingActions(
            onNext = onboardingViewModel::onNext,
            onRequestRole = { roleRequest.launch(container.homeRole.requestIntent()) },
            onHomeSettings = {
                startActivity(Intent(android.provider.Settings.ACTION_HOME_SETTINGS))
            },
            onToggle = onboardingViewModel::onToggle,
            onFavoritesDone = onboardingViewModel::onFavoritesDone,
            onSkipFavorites = onboardingViewModel::onSkipFavorites,
            onFinish = onboardingViewModel::onFinish
        )
    }

    private val backupViewModel: BackupViewModel by viewModels {
        viewModelFactory {
            initializer {
                BackupViewModel(container.exportBackup, container.planImport, container.applyImport)
            }
        }
    }

    private val profilesViewModel: ProfilesViewModel by viewModels {
        viewModelFactory {
            initializer {
                ProfilesViewModel(
                    container.profiles,
                    container.favorites,
                    container.appCatalog,
                    container.activeProfile,
                    container.saveProfile
                )
            }
        }
    }

    private val pauseViewModel: PauseViewModel by viewModels {
        viewModelFactory {
            initializer {
                PauseViewModel(
                    container.appCatalog,
                    container.pauseCounters,
                    container.completePause,
                    container.launchApp
                )
            }
        }
    }

    private val pauseRequester = PauseRequester { key, origin, delay ->
        pauseViewModel.onPauseRequired(key, origin, delay)
    }

    private var safeMode by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        safeMode = container.crashLoopDetector.shouldEnterSafeMode()
        PauseReminderReceiver.dismissFrom(this, intent)
        showPendingPause()
        enableEdgeToEdge()
        setContent {
            val loaded by settingsViewModel.settings.collectAsStateWithLifecycle()
            // Une lecture du disque, quelques millisecondes : on attend plutôt que de clignoter.
            val settings = loaded ?: return@setContent
            val dark = isDark(settings)
            EvenstarTheme(dark, settings.accent, settings.textScale) {
                // Le retour arrière ne quitte jamais l'accueil.
                BackHandler {}
                if (safeMode) {
                    val drawer by drawerViewModel.state.collectAsStateWithLifecycle()
                    SafeModeScreen(
                        drawer.content,
                        drawerViewModel::onAppClick,
                        onHomeSettings = {
                            startActivity(Intent(android.provider.Settings.ACTION_HOME_SETTINGS))
                        },
                        onRetry = {
                            container.crashLoopDetector.reset()
                            safeMode = false
                        }
                    )
                    return@EvenstarTheme
                }
                if (!settings.onboardingDone) {
                    val onboarding by onboardingViewModel.state.collectAsStateWithLifecycle()
                    OnboardingScreen(onboarding, onboardingActions)
                    return@EvenstarTheme
                }
                val home by homeViewModel.state.collectAsStateWithLifecycle()
                val overlay by homeViewModel.overlay.collectAsStateWithLifecycle()
                val pendingRemoval by homeViewModel.pendingRemoval.collectAsStateWithLifecycle()
                val replyStatus by homeViewModel.replyStatus.collectAsStateWithLifecycle()
                Box {
                    EvenstarWallpaper(
                        settings.wallpaper,
                        dark,
                        home.time,
                        Modifier.matchParentSize()
                    )
                    // L'accueil s'efface sous le tiroir : l'heure ne transparaît pas à travers le voile.
                    AnimatedVisibility(
                        visible = overlay != Overlay.Drawer,
                        enter = fadeIn(tween(EvenstarDimens.DRAWER_ANIMATION_MILLIS)),
                        exit = fadeOut(tween(EvenstarDimens.DRAWER_ANIMATION_MILLIS))
                    ) {
                        HomeScreen(
                            home,
                            editing = overlay == Overlay.ManageFavorites,
                            actions = homeActions
                        )
                    }
                    AnimatedVisibility(
                        visible = overlay == Overlay.Drawer,
                        enter =
                        slideInVertically(tween(EvenstarDimens.DRAWER_ANIMATION_MILLIS)) {
                            it / SLIDE_FRACTION
                        } +
                            fadeIn(tween(EvenstarDimens.DRAWER_ANIMATION_MILLIS)),
                        exit = fadeOut(tween(EvenstarDimens.DRAWER_ANIMATION_MILLIS))
                    ) {
                        val drawer by drawerViewModel.state.collectAsStateWithLifecycle()
                        val results by searchViewModel.results.collectAsStateWithLifecycle()
                        DrawerScreen(
                            drawer.content,
                            drawerViewModel::onAppClick,
                            homeViewModel::onCloseOverlay,
                            favorites = drawer.favorites,
                            onToggleFavorite = drawerViewModel::onToggleFavorite,
                            onLongPress = longPressViewModel::onLongPress,
                            search = DrawerSearch(
                                results,
                                searchViewModel::onQueryChange,
                                searchViewModel::onResultClick,
                                searchViewModel::onSubmit,
                                searchViewModel::onMessage
                            )
                        )
                    }
                    (overlay as? Overlay.Settings)?.let {
                        val keywords by settingsViewModel.keywords.collectAsStateWithLifecycle()
                        val contactsAccess by
                            settingsViewModel.contactsAccess.collectAsStateWithLifecycle()
                        val pause by settingsViewModel.pause.collectAsStateWithLifecycle()
                        val calendarDenied by
                            settingsViewModel.calendarDenied.collectAsStateWithLifecycle()
                        SettingsSheet(
                            settings,
                            dark,
                            home.time,
                            settingsActions,
                            keywords,
                            it.page,
                            contactsAccess,
                            pause,
                            home.profileName,
                            calendarDenied
                        )
                    }
                    if (overlay == Overlay.Profiles || overlay == Overlay.ProfileManager) {
                        val profiles by profilesViewModel.state.collectAsStateWithLifecycle()
                        if (overlay == Overlay.Profiles) {
                            ProfilesSheet(
                                profiles,
                                onChoose = profilesViewModel::onChoose,
                                onAutomatic = profilesViewModel::onAutomatic,
                                onManage = homeViewModel::onManageProfiles,
                                onDismiss = homeViewModel::onCloseOverlay
                            )
                        } else {
                            ProfilesScreen(profiles, profilesActions)
                        }
                    }
                    if (overlay == Overlay.Backup) {
                        val backup by backupViewModel.status.collectAsStateWithLifecycle()
                        BackupSheet(backup, backupActions)
                    }
                    val longPress by longPressViewModel.state.collectAsStateWithLifecycle()
                    longPress?.let { LongPressSheet(it, longPressActions) }
                    val pause by pauseViewModel.state.collectAsStateWithLifecycle()
                    pause?.let { PauseOverlay(it, pauseActions) }
                    (overlay as? Overlay.Notification)?.let { shown ->
                        val preview = home.previews[shown.app]
                        val label = home.favorites.find { it.app.key == shown.app }?.app?.label
                        if (preview != null && label != null) {
                            QuickReplySheet(
                                label,
                                preview.latest,
                                failed = replyStatus == ReplyStatus.Failed,
                                onReply = { homeViewModel.onReply(shown.app, it) },
                                onOpen = { homeViewModel.onOpenNotification(shown.app) },
                                onDismiss = homeViewModel::onCloseOverlay
                            )
                        }
                    }
                    if (overlay == Overlay.NotificationSummary) {
                        home.summary?.let {
                            SummarySheet(
                                it.time,
                                home.summaryApps,
                                homeViewModel::onClearSummary,
                                homeViewModel::onCloseOverlay
                            )
                        }
                    }
                    (replyStatus as? ReplyStatus.Sent)?.let {
                        LaunchedEffect(it) {
                            delay(EvenstarDimens.NOTICE_MILLIS)
                            homeViewModel.onReplyStatusShown()
                        }
                        NoticeToast(
                            stringResource(R.string.reply_sent, it.to),
                            Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = EvenstarDimens.ToastBottom)
                        )
                    }
                    pendingRemoval?.let {
                        UndoToast(
                            it.label,
                            homeViewModel::onUndoRemove,
                            Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = EvenstarDimens.ToastBottom)
                        )
                    }
                }
            }
        }
    }

    private val homeActions by lazy {
        HomeActions(
            onOpenDrawer = homeViewModel::onOpenDrawer,
            onFavoriteClick = homeViewModel::onFavoriteClick,
            onOpenSettings = homeViewModel::onOpenSettings,
            onDoneEditing = homeViewModel::onCloseOverlay,
            onRemoveFavorite = homeViewModel::onRemoveFavorite,
            onFavoritesArea = homeViewModel::onFavoritesArea,
            onDockClick = homeViewModel::onDockClick,
            onLongPress = longPressViewModel::onLongPress,
            onShowNotification = homeViewModel::onShowNotification,
            onShowSummary = homeViewModel::onShowSummary,
            onShowProfiles = homeViewModel::onShowProfiles,
            onDismissNotifications = homeViewModel::onDismissNotifications,
            onSimulateCrash = if (BuildConfig.DEBUG) ::simulateCrash else null
        )
    }

    private val longPressActions by lazy {
        LongPressActions(
            onDismiss = longPressViewModel::onDismiss,
            onShortcut = longPressViewModel::onShortcut,
            onToggleFavorite = longPressViewModel::onToggleFavorite,
            onAppInfo = longPressViewModel::onAppInfo,
            onUninstall = longPressViewModel::onUninstall
        )
    }

    private val settingsActions by lazy {
        SettingsActions(
            onDismiss = homeViewModel::onCloseOverlay,
            onTheme = settingsViewModel::onTheme,
            onAccent = settingsViewModel::onAccent,
            onWallpaper = settingsViewModel::onWallpaper,
            onTextScale = settingsViewModel::onTextScale,
            onDockEnabled = settingsViewModel::onDockEnabled,
            onOpenWellbeing = settingsViewModel::onOpenWellbeing,
            onManageFavorites = homeViewModel::onManageFavorites,
            onHistoryEnabled = settingsViewModel::onHistoryEnabled,
            onAddKeyword = settingsViewModel::onAddKeyword,
            onDeleteKeyword = settingsViewModel::onDeleteKeyword,
            onPage = homeViewModel::onOpenSettings,
            onContactsOptIn = settingsViewModel::onContactsOptIn,
            onContactsExplained = settingsViewModel::onContactsExplained,
            onContactsPermission = settingsViewModel::onContactsPermission,
            onCalendarOptIn = settingsViewModel::onCalendarOptIn,
            onCalendarPermission = settingsViewModel::onCalendarPermission,
            onOpenAppDetails = settingsViewModel::onOpenAppDetails,
            onSystemSettingsOptIn = settingsViewModel::onSystemSettingsOptIn,
            onPauseApp = settingsViewModel::onPauseApp,
            onPauseDelay = settingsViewModel::onPauseDelay,
            onPauseSchedule = settingsViewModel::onPauseSchedule,
            onOpenAccessibility = settingsViewModel::onOpenAccessibility,
            onNotificationPreviews = settingsViewModel::onNotificationPreviews,
            onOpenNotificationAccess = settingsViewModel::onOpenNotificationAccess,
            onOpenProfiles = homeViewModel::onManageProfiles,
            onOpenBackup = homeViewModel::onOpenBackup
        )
    }

    private val backupActions by lazy {
        BackupActions(
            suggestedName = backupViewModel::suggestedName,
            onExport = backupViewModel::onExport,
            onImportFile = backupViewModel::onImportFile,
            onConfirmImport = backupViewModel::onConfirmImport,
            onCancelImport = backupViewModel::onDismiss,
            onDismiss = {
                backupViewModel.onDismiss()
                homeViewModel.onCloseOverlay()
            }
        )
    }

    private val profilesActions by lazy {
        ProfilesActions(
            onSave = profilesViewModel::onSave,
            onDelete = profilesViewModel::onDelete,
            onDismiss = homeViewModel::onCloseOverlay
        )
    }

    private val pauseActions by lazy {
        PauseActions(
            onContinue = pauseViewModel::onContinue,
            onIntention = pauseViewModel::onIntention,
            onDuration = pauseViewModel::onDuration,
            onOpen = pauseViewModel::onOpen,
            onGiveUp = pauseViewModel::onGiveUp
        )
    }

    /** Thème « Système » : d'après le fond Android s'il est visible, sinon d'après Android. */
    @Composable
    private fun isDark(settings: Settings): Boolean = when (settings.theme) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> if (settings.wallpaper == WallpaperMode.SYSTEM) {
            // Texte clair sur fond sombre et inversement, d'après le fond d'écran.
            !wallpaperSupportsDarkText()
        } else {
            isSystemInDarkTheme()
        }
    }

    override fun onResume() {
        super.onResume()
        homeViewModel.onResume()
        onboardingViewModel.onResume()
    }

    // Appui sur la touche Accueil alors que l'accueil est déjà affiché : on referme la surcouche.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        PauseReminderReceiver.dismissFrom(this, intent)
        homeViewModel.onCloseOverlay()
        longPressViewModel.onDismiss()
        showPendingPause()
    }

    /** « Pause partout » : une app sous pause vient de s'ouvrir hors d'Evenstar. */
    private fun showPendingPause() {
        val interception = container.pauseOverlay.take() ?: return
        // Le plus souvent depuis une notification ; renoncer laisse sur l'accueil.
        pauseViewModel.onPauseRequired(
            interception.key,
            LaunchOrigin.NOTIFICATION,
            interception.delay
        )
    }

    private fun simulateCrash(): Unit = error("Plantage simulé depuis le menu développeur")

    private companion object {
        // Le tiroir part d'un dixième de sa hauteur sous sa place finale.
        const val SLIDE_FRACTION = 10
    }
}
