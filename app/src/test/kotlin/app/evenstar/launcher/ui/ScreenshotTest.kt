package app.evenstar.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import app.evenstar.domain.apps.AppShortcut
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.apps.LaunchOrigin
import app.evenstar.domain.apps.LongPressMenu
import app.evenstar.domain.calendar.EventDay
import app.evenstar.domain.calendar.NextEventLine
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.drawer.BuildDrawerSections
import app.evenstar.domain.favorites.Favorite
import app.evenstar.domain.home.ComputeFavoriteCapacity
import app.evenstar.domain.home.ComputeHomeLayout
import app.evenstar.domain.home.DockRole
import app.evenstar.domain.home.HomeInput
import app.evenstar.domain.home.SortAndSizeFavorites
import app.evenstar.domain.notifications.ConversationMessage
import app.evenstar.domain.notifications.NotificationItem
import app.evenstar.domain.notifications.NotificationPreview
import app.evenstar.domain.notifications.SummaryBadge
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import app.evenstar.domain.profiles.FavoriteProfile
import app.evenstar.domain.search.AppResult
import app.evenstar.domain.search.ContactResult
import app.evenstar.domain.search.ConversionResult
import app.evenstar.domain.search.HistoryResult
import app.evenstar.domain.search.KeywordResult
import app.evenstar.domain.search.SearchSection
import app.evenstar.domain.search.SectionResults
import app.evenstar.domain.search.SystemSettingResult
import app.evenstar.domain.search.WebResult
import app.evenstar.domain.search.contacts.Contact
import app.evenstar.domain.search.convert.UnitConverter
import app.evenstar.domain.search.keywords.Keyword
import app.evenstar.domain.search.settings.SystemSettingEntry
import app.evenstar.domain.settings.Accent
import app.evenstar.domain.settings.Settings
import app.evenstar.domain.settings.WallpaperMode
import app.evenstar.domain.usage.UsageScores
import app.evenstar.launcher.ui.backup.BackupActions
import app.evenstar.launcher.ui.backup.BackupSheet
import app.evenstar.launcher.ui.backup.BackupStatus
import app.evenstar.launcher.ui.drawer.DrawerScreen
import app.evenstar.launcher.ui.drawer.DrawerSearch
import app.evenstar.launcher.ui.home.HomeActions
import app.evenstar.launcher.ui.home.HomeScreen
import app.evenstar.launcher.ui.home.HomeUiState
import app.evenstar.launcher.ui.longpress.LongPressActions
import app.evenstar.launcher.ui.longpress.LongPressSheet
import app.evenstar.launcher.ui.longpress.LongPressUiState
import app.evenstar.launcher.ui.notifications.QuickReplySheet
import app.evenstar.launcher.ui.onboarding.OnboardingActions
import app.evenstar.launcher.ui.onboarding.OnboardingScreen
import app.evenstar.launcher.ui.onboarding.OnboardingStep
import app.evenstar.launcher.ui.onboarding.OnboardingUiState
import app.evenstar.launcher.ui.pause.PauseActions
import app.evenstar.launcher.ui.pause.PauseOverlay
import app.evenstar.launcher.ui.pause.PauseStep
import app.evenstar.launcher.ui.pause.PauseUiState
import app.evenstar.launcher.ui.profiles.ProfileRow
import app.evenstar.launcher.ui.profiles.ProfilesActions
import app.evenstar.launcher.ui.profiles.ProfilesScreen
import app.evenstar.launcher.ui.profiles.ProfilesSheet
import app.evenstar.launcher.ui.profiles.ProfilesUiState
import app.evenstar.launcher.ui.safety.SafeModeScreen
import app.evenstar.launcher.ui.settings.PauseAppChoice
import app.evenstar.launcher.ui.settings.PauseSettingsState
import app.evenstar.launcher.ui.settings.SettingsActions
import app.evenstar.launcher.ui.settings.SettingsPage
import app.evenstar.launcher.ui.settings.SettingsSheet
import app.evenstar.launcher.ui.theme.EvenstarTheme
import app.evenstar.launcher.ui.wallpaper.EvenstarWallpaper
import com.github.takahirom.roborazzi.captureRoboImage
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Qualifiers complets (densité comprise) : avec "w390dp-h844dp" seul, la capture sort vide.
private const val DEVICE = "-normal-long-notround-any-420dpi-keyshidden-nonav"

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// ponytail: API 36, car sous Robolectric 4.18 + API 37 seule la 1re capture de la JVM est dessinée.
// Repasser à 37 quand une version de Robolectric corrige ce rendu.
@Config(sdk = [36])
class ScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    @Config(qualifiers = "w360dp-h640dp$DEVICE")
    fun small() = capture("home_360x640")

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun phone() = capture("home_390x844")

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun previews() = capture("home_390x844_previews") { Home(previews = true) }

    @Test
    @Config(qualifiers = "w360dp-h640dp$DEVICE")
    fun smallPreviews() = capture("home_360x640_previews") { Home(previews = true) }

    @Test
    @Config(qualifiers = "w600dp-h1000dp$DEVICE")
    fun tablet() = capture("home_600x1000")

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun largeText() = capture("home_390x844_text200", fontScale = 2f)

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun lightWallpaper() =
        capture("home_390x844_light_wallpaper", wallpaper = LIGHT_WALLPAPER_STAND_IN)

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun manageFavorites() = capture("home_390x844_manage") { Home(editing = true) }

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun drawer() = capture("drawer_390x844") {
        val withRecents = sampleDrawer.copy(
            recents = sampleDrawer.sections.flatMap {
                it.apps
            }.take(2)
        )
        DrawerScreen(
            withRecents,
            onAppClick = {},
            onClose = {},
            favorites = setOf(withRecents.recents.first().key),
            onToggleFavorite = {},
            search = DrawerSearch(
                listOf(
                    SectionResults(
                        SearchSection.HISTORY,
                        listOf(HistoryResult("météo Abidjan"), HistoryResult("12 km en mi"))
                    )
                ),
                {},
                {},
                {}
            )
        )
    }

    /** « ca » : préfixe (Calculatrice) devant sous-séquence (Appareil photo), web en dernier. */
    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun search() = capture("drawer_390x844_search", act = {
        compose.onNode(hasSetTextAction()).performTextInput("ca")
    }) {
        val apps = sampleDrawer.sections.flatMap { it.apps }
        val results = listOf("Calculatrice", "Appareil photo").map { label ->
            AppResult(apps.first { it.label == label }, 0)
        }
        DrawerScreen(
            sampleDrawer,
            onAppClick = {},
            onClose = {},
            onLongPress = {},
            search = DrawerSearch(
                listOf(
                    SectionResults(SearchSection.APPS, results),
                    SectionResults(SearchSection.WEB, listOf(WebResult("ca")))
                ),
                {},
                {},
                {}
            )
        )
    }

    /** « wa » avec les sources activées : contact (appel, message), réglage, puis le web. */
    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun sources() = capture("drawer_390x844_sources", act = {
        compose.onNode(hasSetTextAction()).performTextInput("wa")
    }) {
        DrawerScreen(
            sampleDrawer,
            onAppClick = {},
            onClose = {},
            onLongPress = {},
            search = DrawerSearch(
                listOf(
                    SectionResults(
                        SearchSection.CONTACTS,
                        listOf(ContactResult(Contact(1, "Awa Koné", "+225 07 00 00 00 01"), 0))
                    ),
                    SectionResults(
                        SearchSection.SETTINGS,
                        listOf(
                            SystemSettingResult(
                                SystemSettingEntry("wifi", "Wi-Fi", emptyList()),
                                0
                            )
                        )
                    ),
                    SectionResults(SearchSection.WEB, listOf(WebResult("wa")))
                ),
                {},
                {},
                {}
            )
        )
    }

    /** « y lofi » : mot-clé YouTube en tête, puis le web. */
    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun keyword() = capture("drawer_390x844_keyword", act = {
        compose.onNode(hasSetTextAction()).performTextInput("y lofi")
    }) {
        val youtube = Keyword("y", "https://www.youtube.com/results?search_query={q}", "YouTube")
        DrawerScreen(
            sampleDrawer,
            onAppClick = {},
            onClose = {},
            onLongPress = {},
            search = DrawerSearch(
                listOf(
                    SectionResults(SearchSection.KEYWORDS, listOf(KeywordResult(youtube, "lofi"))),
                    SectionResults(SearchSection.WEB, listOf(WebResult("y lofi")))
                ),
                {},
                {},
                {}
            )
        )
    }

    /** « 50 € » : conversion en FCFA au format français, en tête, puis le web. */
    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun conversion() = capture("drawer_390x844_conversion", act = {
        compose.onNode(hasSetTextAction()).performTextInput("50 €")
    }) {
        DrawerScreen(
            sampleDrawer,
            onAppClick = {},
            onClose = {},
            onLongPress = {},
            search = DrawerSearch(
                listOf(
                    SectionResults(
                        SearchSection.CALC,
                        listOf(ConversionResult(UnitConverter.parse("50 €")!!))
                    ),
                    SectionResults(SearchSection.WEB, listOf(WebResult("50 €")))
                ),
                {},
                {},
                {}
            )
        )
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun summary() = capture("home_390x844_summary") { Home(previews = true, summary = true) }

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun agenda() = capture("home_390x844_agenda") {
        Home(profileName = "Tous les jours", nextEvent = DENTIST)
    }

    /** Petit écran : heure réduite, sans ligne d'agenda. */
    @Test
    @Config(qualifiers = "w360dp-h640dp$DEVICE")
    fun smallAgenda() = capture("home_360x640_agenda") {
        Home(profileName = "Tous les jours", nextEvent = DENTIST)
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun profiles() = capture("home_390x844_profiles") {
        Box(Modifier.fillMaxSize()) {
            Home(profileName = "Soir")
            ProfilesSheet(PROFILES, onChoose = {}, onAutomatic = {}, onManage = {}, onDismiss = {})
        }
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun profileEdit() = capture("profile_390x844_edit") {
        Box(Modifier.fillMaxSize()) {
            Home(profileName = "Soir")
            ProfilesScreen(PROFILES, ProfilesActions({ _, _ -> }, {}, {}), initiallyEditing = 3)
        }
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun onboardingWelcome() = capture("onboarding_390x844_welcome") {
        Onboarding(OnboardingStep.WELCOME)
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun onboardingRole() = capture("onboarding_390x844_role") {
        Onboarding(OnboardingStep.HOME_ROLE)
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun onboardingFavorites() = capture("onboarding_390x844_favorites") {
        Onboarding(OnboardingStep.FAVORITES)
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun onboardingReady() = capture("onboarding_390x844_ready") {
        Onboarding(OnboardingStep.READY)
    }

    @Composable
    private fun Onboarding(step: OnboardingStep) {
        val apps = listOf(
            "WhatsApp", "Gmail", "Cartes", "Notes", "Spotify",
            "Photos", "YouTube", "Agenda", "Banque", "Horloge"
        ).map { InstalledApp(AppKey("pkg.$it", "Main", UserProfileKind.PERSONAL), it) }
        OnboardingScreen(
            OnboardingUiState(step, apps, apps.take(3).map { it.key }),
            OnboardingActions({}, {}, {}, {}, {}, {}, {})
        )
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun backup() = capture("backup_390x844_imported") {
        Box(Modifier.fillMaxSize()) {
            Home(profileName = "Tous les jours")
            BackupSheet(
                BackupStatus.Imported(missingApps = 2),
                BackupActions({ "evenstar-2026-12-21.json" }, {}, {}, {}, {}, {})
            )
        }
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun quickReply() = capture("home_390x844_reply") {
        Box(Modifier.fillMaxSize()) {
            Home(previews = true)
            val whatsapp = AppKey("pkg.WhatsApp", "Main", UserProfileKind.PERSONAL)
            QuickReplySheet(
                "WhatsApp",
                previewsOf(
                    listOf(
                        InstalledApp(whatsapp, "WhatsApp"),
                        InstalledApp(AppKey("pkg.Gmail", "Main", UserProfileKind.PERSONAL), "Gmail")
                    )
                ).getValue(whatsapp).latest.copy(
                    messages = listOf(
                        ConversationMessage("Awa Koné", "Tu es dispo ce soir ?"),
                        ConversationMessage(null, "Oui, après le travail"),
                        ConversationMessage("Awa Koné", "On se retrouve à 19h ?")
                    )
                ),
                failed = false,
                onReply = {},
                onOpen = {},
                onDismiss = {}
            )
        }
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun longPress() = capture("home_390x844_long_press") {
        Box(Modifier.fillMaxSize()) {
            Home()
            val maps = InstalledApp(AppKey("pkg.Maps", "Main", UserProfileKind.PERSONAL), "Maps")
            LongPressSheet(
                LongPressUiState(
                    maps,
                    LongPressMenu(
                        listOf("Domicile", "Travail").map { AppShortcut(it, it, maps.key) },
                        isFavorite = true,
                        canUninstall = true
                    )
                ),
                LongPressActions({}, {}, {}, {}, {})
            )
        }
    }

    /** Réglages sur le fond « Vivant » : page Apparence en 2 thèmes × 4 accents, liste, Recherche. */
    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun settings() {
        var shown by mutableStateOf(true to Accent.AMBER)
        var page by mutableStateOf<SettingsPage?>(SettingsPage.APPEARANCE)
        compose.setContent {
            val (dark, accent) = shown
            val settings = Settings(accent = accent, wallpaper = WallpaperMode.LIVING)
            EvenstarTheme(dark, accent) {
                Box(Modifier.fillMaxSize()) {
                    EvenstarWallpaper(
                        settings.wallpaper,
                        dark,
                        NINE_FIFTEEN,
                        Modifier.matchParentSize()
                    )
                    Home()
                    SettingsSheet(
                        settings,
                        dark,
                        NINE_FIFTEEN,
                        SettingsActions({}, {}, {}, {}, {}, {}, {}, {}),
                        listOf(
                            Keyword.of(
                                "y",
                                "https://www.youtube.com/results?search_query={q}",
                                "YouTube"
                            )!!
                        ),
                        page,
                        pause = PauseSettingsState(
                            listOf("Agenda", "Instagram", "Notes", "YouTube").map {
                                PauseAppChoice(
                                    InstalledApp(
                                        AppKey("pkg.$it", "Main", UserProfileKind.PERSONAL),
                                        it
                                    ),
                                    paused = it == "YouTube" || it == "Instagram"
                                )
                            },
                            gaveUpThisWeek = 4,
                            openedToday = 2
                        )
                    )
                }
            }
        }
        for (dark in listOf(true, false)) {
            for (accent in Accent.entries) {
                shown = dark to accent
                compose.waitForIdle()
                val theme = if (dark) "dark" else "light"
                compose.onRoot().captureRoboImage(
                    "src/test/snapshots/settings_390x844_${theme}_${accent.name.lowercase()}.png"
                )
            }
        }
        shown = true to Accent.AMBER
        for ((name, shownPage) in listOf(
            "list" to null,
            "search" to SettingsPage.SEARCH,
            "pause" to SettingsPage.PAUSE
        )) {
            page = shownPage
            compose.waitForIdle()
            compose.onRoot().captureRoboImage("src/test/snapshots/settings_390x844_$name.png")
        }
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun pauseBreathe() = capture("pause_390x844_breathe") {
        PauseOverlay(samplePause, noPauseActions)
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun pauseIntention() = capture("pause_390x844_intention") {
        PauseOverlay(
            samplePause.copy(
                remainingSeconds = 0,
                step = PauseStep.INTENTION,
                intention = "Me détendre"
            ),
            noPauseActions
        )
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun pauseLargeText() = capture("pause_390x844_intention_text200", fontScale = 2f) {
        PauseOverlay(
            samplePause.copy(remainingSeconds = 0, step = PauseStep.INTENTION),
            noPauseActions
        )
    }

    private val samplePause = PauseUiState(
        AppKey("pkg.youtube", "Main", UserProfileKind.PERSONAL),
        LaunchOrigin.FAVORITE,
        "YouTube",
        totalSeconds = 9,
        remainingSeconds = 6,
        openingNumber = 3,
        gaveUpThisWeek = 4
    )
    private val noPauseActions = PauseActions({}, {}, {}, {}, {})

    @Test
    @Config(qualifiers = "w390dp-h844dp$DEVICE")
    fun safeMode() = capture("safe_mode_390x844") {
        SafeModeScreen(sampleDrawer, onAppClick = {}, onHomeSettings = {}, onRetry = {})
    }

    private val sampleDrawer = BuildDrawerSections()(
        listOf(
            "Agenda",
            "Appareil photo",
            "Banque",
            "Calculatrice",
            "Chrome",
            "Éditeur",
            "1Password"
        )
            .map { InstalledApp(AppKey("pkg.$it", "Main", UserProfileKind.PERSONAL), it) },
        emptyList()
    )

    private fun capture(
        name: String,
        fontScale: Float = 1f,
        wallpaper: Color = WALLPAPER_STAND_IN,
        act: () -> Unit = {},
        screen: @Composable () -> Unit = { Home() }
    ) {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                Box(Modifier.fillMaxSize().background(wallpaper)) {
                    EvenstarTheme(dark = wallpaper.luminance() < 0.5f) {
                        screen()
                    }
                }
            }
        }
        act()
        compose.onRoot().captureRoboImage("src/test/snapshots/$name.png")
    }

    /** Accueil avec 7 favoris : la capacité suit la hauteur réelle, comme dans l'app. */
    @Composable
    private fun Home(
        editing: Boolean = false,
        previews: Boolean = false,
        summary: Boolean = false,
        profileName: String? = null,
        nextEvent: NextEventLine? = null
    ) {
        var area by remember { mutableStateOf(0f to 1f) }
        val apps = (FAVORITE_USES.keys + DOCK_APPS.values).map {
            InstalledApp(AppKey("pkg.$it", "Main", UserProfileKind.PERSONAL), it)
        }
        val favorites = apps.filter { it.label in FAVORITE_USES }
        val layout = ComputeHomeLayout(ComputeFavoriteCapacity(), SortAndSizeFavorites())(
            HomeInput(
                installed = apps,
                favorites = favorites.map { Favorite(it.key, DEFAULT_PROFILE_ID, Instant.EPOCH) },
                scores = UsageScores(
                    apps.associate { it.key to FAVORITE_USES[it.label].orZero() }
                ),
                availableHeightDp = area.first,
                fontScale = area.second,
                dockPackages = DOCK_APPS.mapValues { "pkg.${it.value}" },
                previewRows = if (previews) 2 else 0
            )
        )
        HomeScreen(
            HomeUiState(
                LocalTime.of(9, 15),
                layout.favorites,
                layout.hiddenFavoriteCount,
                layout.dock,
                if (previews) previewsOf(apps) else emptyMap(),
                if (summary) summaryOf(apps) else null,
                profileName = profileName,
                nextEvent = nextEvent
            ),
            editing,
            HomeActions(
                onOpenDrawer = {},
                onFavoriteClick = {},
                onOpenSettings = {},
                onDoneEditing = {},
                onRemoveFavorite = {},
                onFavoritesArea = { height, scale -> area = height to scale },
                onDockClick = {},
                onLongPress = {}
            )
        )
    }

    /** Le résumé de la maquette : 7 notifications non urgentes. */
    private fun summaryOf(apps: List<InstalledApp>): SummaryBadge {
        val promo = previewsOf(apps).values.first().latest.copy(category = "promo")
        return SummaryBadge(EvenstarRules.SUMMARY_DEFAULT_TIME, List(7) { promo })
    }

    /** Les messages de la maquette : 3 de WhatsApp, 1 de Gmail. */
    private fun previewsOf(apps: List<InstalledApp>): Map<AppKey, NotificationPreview> {
        fun preview(
            label: String,
            from: String,
            text: String,
            count: Int
        ): Pair<AppKey, NotificationPreview> {
            val key = apps.first { it.label == label }.key
            val item = NotificationItem(
                label,
                key.packageName,
                key.profile,
                from,
                text,
                Instant.EPOCH,
                "msg",
                isConversation = true,
                importanceHigh = false,
                canReply = true
            )
            return key to NotificationPreview(item, List(count) { "$label$it" })
        }
        return mapOf(
            preview("WhatsApp", "Awa Koné", "On se retrouve à 19h ?", 3),
            preview("Gmail", "Banque", "Votre relevé de novembre est disponible", 1)
        )
    }

    private companion object {
        fun app(label: String) =
            InstalledApp(AppKey("pkg.$label", "Main", UserProfileKind.PERSONAL), label)

        fun profile(id: Long, name: String, days: Set<DayOfWeek>, start: Int, end: Int) =
            FavoriteProfile(id, name, days, LocalTime.of(start, 0), LocalTime.of(end, 0), true)

        val DENTIST = NextEventLine("Dentiste", EventDay.TODAY, LocalTime.of(14, 30))

        val PROFILES = ProfilesUiState(
            listOf(
                ProfileRow(
                    profile(DEFAULT_PROFILE_ID, "Tous les jours", DayOfWeek.entries.toSet(), 0, 0),
                    listOf(app("WhatsApp"), app("Notes"))
                ),
                ProfileRow(
                    profile(2, "Travail", DayOfWeek.entries.take(5).toSet(), 8, 18),
                    listOf(app("Gmail"), app("Agenda"), app("Notes"))
                ),
                ProfileRow(
                    profile(3, "Soir", DayOfWeek.entries.toSet(), 18, 23),
                    listOf(app("WhatsApp"), app("Spotify"), app("Cartes"))
                ),
                ProfileRow(
                    profile(4, "Week-end", DayOfWeek.entries.takeLast(2).toSet(), 0, 0),
                    listOf(app("Photos"), app("Cartes"), app("YouTube"))
                )
            ),
            activeId = 3,
            automatic = true
        )

        val FAVORITE_USES = mapOf(
            "WhatsApp" to 42,
            "Gmail" to 25,
            "Cartes" to 12,
            "Notes" to 8,
            "Spotify" to 5,
            "Photos" to 2,
            "Banque" to 0
        )
        val DOCK_APPS = mapOf(
            DockRole.PHONE to "Téléphone",
            DockRole.MESSAGES to "Messages",
            DockRole.CAMERA to "Appareil photo",
            DockRole.BROWSER to "Chrome"
        )

        fun Int?.orZero() = this ?: 0

        // Fond neutre à la place du fond d'écran du téléphone.
        val NINE_FIFTEEN: LocalTime = LocalTime.of(9, 15)
        val WALLPAPER_STAND_IN = Color(0xFF0E0F12)
        val LIGHT_WALLPAPER_STAND_IN = Color(0xFFE8EEF8)
    }
}
