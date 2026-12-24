package app.evenstar.launcher.ui.settings

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeAppCatalog
import app.evenstar.domain.fakes.FakeCalendarSource
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.FakeContactsSource
import app.evenstar.domain.fakes.InMemoryKeywordStore
import app.evenstar.domain.fakes.InMemoryPauseEventStore
import app.evenstar.domain.fakes.InMemoryPauseRuleStore
import app.evenstar.domain.fakes.InMemorySearchHistoryStore
import app.evenstar.domain.fakes.InMemorySettingsStore
import app.evenstar.domain.fakes.RecordingExternalActions
import app.evenstar.domain.pause.PauseCounters
import app.evenstar.domain.pause.PauseEvent
import app.evenstar.domain.pause.PauseOutcome
import app.evenstar.domain.pause.PauseRule
import app.evenstar.domain.pause.PauseSchedule
import app.evenstar.domain.permissions.PermissionStatus
import app.evenstar.domain.search.history.SetSearchHistoryEnabled
import app.evenstar.domain.search.keywords.Keyword
import app.evenstar.domain.settings.Accent
import app.evenstar.domain.settings.Settings
import app.evenstar.domain.settings.WallpaperMode
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SettingsViewModelTest {
    private val store = InMemorySettingsStore()
    private val external = RecordingExternalActions()
    private val keywords = InMemoryKeywordStore()
    private val history = InMemorySearchHistoryStore()
    private val contacts = FakeContactsSource(permission = PermissionStatus.DENIED)
    private val calendar = FakeCalendarSource(permission = PermissionStatus.DENIED)
    private val vm by lazy {
        SettingsViewModel(
            store,
            external,
            keywords,
            SetSearchHistoryEnabled(store, history),
            contacts,
            calendar,
            FakeAppCatalog(listOf(youtube, agenda)),
            pauseRules,
            PauseCounters(pauseEvents, FakeClock(Instant.parse("2026-12-22T10:00:00Z")))
        )
    }
    private val youtube =
        InstalledApp(AppKey("pkg.youtube", "Main", UserProfileKind.PERSONAL), "YouTube")
    private val agenda =
        InstalledApp(AppKey("pkg.agenda", "Main", UserProfileKind.PERSONAL), "Agenda")
    private val pauseRules = InMemoryPauseRuleStore()
    private val pauseEvents = InMemoryPauseEventStore()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `pause lists every app alphabetically and switches its rule`() = runTest {
        pauseEvents.record(
            PauseEvent(
                youtube.key,
                Instant.parse("2026-12-22T09:00:00Z"),
                PauseOutcome.GAVE_UP,
                null,
                null
            )
        )
        vm.onPauseApp(youtube.key, true)

        assertEquals(
            PauseSettingsState(
                listOf(PauseAppChoice(agenda, false), PauseAppChoice(youtube, true)),
                gaveUpThisWeek = 1,
                openedToday = 0
            ),
            vm.pause.first { state -> state.apps.any { it.paused } }
        )
        assertEquals(listOf(PauseRule(youtube.key, active = true)), pauseRules.rules.value)
    }

    @Test
    fun `pause delay and schedule are saved`() = runTest {
        vm.onPauseDelay(10)
        vm.onPauseSchedule(PauseSchedule.EVENING)

        val saved = store.settings.first()
        assertEquals(10, saved.pauseBaseDelaySeconds)
        assertEquals(PauseSchedule.EVENING, saved.pauseSchedule)
    }

    @Test
    fun `valid keyword is saved, invalid one is refused`() {
        val url = "https://www.twitch.tv/search?term={q}"

        assertFalse(vm.onAddKeyword("t", "https://www.twitch.tv/", "Twitch"))
        assertTrue(vm.onAddKeyword("T", url, "Twitch"))

        assertEquals(listOf(Keyword("t", url, "Twitch")), vm.keywords.value)
        vm.onDeleteKeyword("t")
        assertEquals(emptyList<Keyword>(), vm.keywords.value)
    }

    @Test
    fun `turning history off saves the setting and clears it`() = runTest {
        history.record("lofi", Instant.EPOCH)

        vm.onHistoryEnabled(false)

        assertFalse(store.settings.value.historyEnabled)
        assertEquals(emptyList<String>(), history.recent(5))
    }

    @Test
    fun `changing accent updates settings`() {
        vm.onAccent(Accent.CORAL)
        vm.onWallpaper(WallpaperMode.LIVING)
        vm.onDockEnabled(false)

        val expected =
            Settings(accent = Accent.CORAL, wallpaper = WallpaperMode.LIVING, dockEnabled = false)
        assertEquals(expected, store.settings.value)
        assertEquals(expected, vm.settings.value)
    }

    @Test
    fun `notification previews persist and open Android access settings`() = runTest {
        vm.onNotificationPreviews(true)
        vm.onOpenNotificationAccess()

        assertTrue(store.settings.value.notificationPreviews)
        assertEquals(
            listOf(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS),
            external.systemSettingsOpened
        )
    }

    @Test
    fun `pause everywhere opens Android accessibility settings`() {
        vm.onOpenAccessibility()

        assertEquals(
            listOf(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS),
            external.systemSettingsOpened
        )
    }

    @Test
    fun `wellbeing link opens the external screen`() {
        vm.onOpenWellbeing()

        assertEquals(1, external.wellbeingOpened)
    }

    @Test
    fun `contacts without permission are explained first, then enabled once granted`() {
        vm.onContactsOptIn(true)
        assertEquals(ContactsAccess.EXPLAIN, vm.contactsAccess.value)
        assertFalse(store.settings.value.contactsOptIn)

        vm.onContactsExplained()
        contacts.permission = PermissionStatus.GRANTED
        vm.onContactsPermission(true)

        assertEquals(ContactsAccess.NONE, vm.contactsAccess.value)
        assertTrue(store.settings.value.contactsOptIn)
    }

    @Test
    fun `permission denied exposes denied state and a way to Android settings`() {
        vm.onContactsOptIn(true)
        vm.onContactsExplained()
        vm.onContactsPermission(false)

        assertEquals(ContactsAccess.DENIED, vm.contactsAccess.value)
        assertFalse(store.settings.value.contactsOptIn)
        vm.onOpenAppDetails()
        assertEquals(1, external.appDetailsOpened)
    }

    @Test
    fun `permission removed in Android turns the opt-in off`() {
        runTest { store.update { it.copy(contactsOptIn = true) } }

        assertEquals(ContactsAccess.DENIED, vm.contactsAccess.value)
        assertFalse(store.settings.value.contactsOptIn)
    }

    @Test
    fun `calendar without permission asks Android, then turns on once granted`() {
        assertFalse(vm.onCalendarOptIn(true))
        assertFalse(store.settings.value.calendarOptIn)

        calendar.permission = PermissionStatus.GRANTED
        vm.onCalendarPermission(true)

        assertTrue(store.settings.value.calendarOptIn)
        assertFalse(vm.calendarDenied.value)
    }

    @Test
    fun `calendar refused shows the denied state`() {
        vm.onCalendarOptIn(true)
        vm.onCalendarPermission(false)

        assertTrue(vm.calendarDenied.value)
        assertFalse(store.settings.value.calendarOptIn)
    }

    @Test
    fun `calendar permission removed in Android turns the opt-in off`() {
        runTest { store.update { it.copy(calendarOptIn = true) } }

        assertTrue(vm.calendarDenied.value)
        assertFalse(store.settings.value.calendarOptIn)
    }

    @Test
    fun `calendar turns off without asking`() {
        calendar.permission = PermissionStatus.GRANTED
        runTest { store.update { it.copy(calendarOptIn = true) } }

        assertTrue(vm.onCalendarOptIn(false))
        assertFalse(store.settings.value.calendarOptIn)
    }

    @Test
    fun `system settings opt-in needs no permission`() {
        vm.onSystemSettingsOptIn(true)

        assertTrue(store.settings.value.systemSettingsOptIn)
    }
}
