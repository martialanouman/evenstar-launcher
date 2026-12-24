package app.evenstar.launcher.ui.home

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.apps.LaunchApp
import app.evenstar.domain.apps.LaunchOrigin
import app.evenstar.domain.calendar.CalendarEvent
import app.evenstar.domain.calendar.EventDay
import app.evenstar.domain.calendar.NextEvent
import app.evenstar.domain.calendar.NextEventLine
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeAppCatalog
import app.evenstar.domain.fakes.FakeCalendarSource
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.FakeNotificationFeed
import app.evenstar.domain.fakes.InMemoryFavoriteStore
import app.evenstar.domain.fakes.InMemoryLaunchEventStore
import app.evenstar.domain.fakes.InMemoryPauseEventStore
import app.evenstar.domain.fakes.InMemoryPauseRuleStore
import app.evenstar.domain.fakes.InMemoryProfileStore
import app.evenstar.domain.fakes.InMemorySettingsStore
import app.evenstar.domain.fakes.RecordingAppLauncher
import app.evenstar.domain.favorites.AddFavorite
import app.evenstar.domain.favorites.RemoveFavorite
import app.evenstar.domain.home.ObserveHomeLayout
import app.evenstar.domain.notifications.NotificationItem
import app.evenstar.domain.pause.PauseGate
import app.evenstar.domain.pause.PauseRule
import app.evenstar.domain.profiles.ActiveProfile
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import app.evenstar.domain.settings.Settings
import app.evenstar.domain.usage.LaunchEvent
import app.evenstar.domain.usage.PurgeOldLaunchEvents
import app.evenstar.launcher.ui.pause.PauseRequester
import app.evenstar.launcher.ui.settings.SettingsPage
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class HomeViewModelTest {
    private val now = Instant.parse("2026-12-21T08:15:00Z")
    private val events = InMemoryLaunchEventStore()
    private val favorites = InMemoryFavoriteStore()
    private val launcher = RecordingAppLauncher()
    private val a = app("A")
    private val b = app("B")
    private val catalog = FakeAppCatalog(listOf(a, b))
    private val pauseRules = InMemoryPauseRuleStore()
    private val pauses = mutableListOf<Triple<AppKey, LaunchOrigin, Duration>>()
    private val settings = InMemorySettingsStore(Settings(notificationPreviews = true))
    private val notifications = FakeNotificationFeed()
    private val calendar = FakeCalendarSource()

    // Le délai d'annulation n'avance jamais : le retrait reste en attente.
    private val profiles = InMemoryProfileStore()
    private val clock = FakeClock(now)
    private val active by lazy { ActiveProfile(profiles, settings, clock) }
    private val removeFavorite by lazy { RemoveFavorite(favorites, active, TestScope()) }

    private fun app(label: String) =
        InstalledApp(AppKey("pkg.$label", "Main", UserProfileKind.PERSONAL), label)

    private fun vm(at: Instant = now): HomeViewModel {
        clock.instant = at
        return HomeViewModel(
            clock,
            PurgeOldLaunchEvents(events, clock),
            ObserveHomeLayout(
                catalog,
                favorites,
                events,
                clock,
                InMemorySettingsStore(),
                { emptyMap() },
                active
            ),
            catalog,
            LaunchApp(
                launcher,
                events,
                PauseGate(pauseRules, InMemoryPauseEventStore(), InMemorySettingsStore(), clock),
                clock
            ),
            AddFavorite(favorites, clock, active),
            removeFavorite,
            PauseRequester { key, origin, delay -> pauses += Triple(key, origin, delay) },
            settings,
            notifications,
            notifications,
            active,
            NextEvent(calendar, clock)
        )
    }

    private suspend fun favorite(vararg apps: InstalledApp) =
        apps.forEach { favorites.add(it.key, DEFAULT_PROFILE_ID, now) }

    private fun message(key: String, app: InstalledApp, at: Long) = NotificationItem(
        key,
        app.key.packageName,
        app.key.profile,
        "Awa Koné",
        "On se retrouve à 19h ?",
        Instant.ofEpochSecond(at),
        "msg",
        isConversation = true,
        importanceHigh = false,
        canReply = true
    )

    private fun promo(key: String, app: InstalledApp) = message(key, app, 0)
        .copy(category = "promo", isConversation = false, canReply = false)

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `resume purges launches older than the usage window`() = runTest {
        events.record(LaunchEvent(a.key, now - Duration.ofDays(31)))

        vm().onResume()

        assertEquals(emptyList<LaunchEvent>(), events.events.value)
    }

    @Test
    fun `chip shows the active profile, recomputed on resume`() = runTest {
        // Lundi 09:15 à Paris : Travail jusqu'à 10:00.
        profiles.save(
            InMemoryProfileStore.DEFAULT.copy(id = 0, name = "Travail", end = LocalTime.of(10, 0))
        )
        val vm = vm()
        assertEquals("Travail", vm.state.first { it.profileName != null }.profileName)

        clock.advanceBy(Duration.ofHours(1))
        vm.onResume()

        assertEquals("Tous les jours", vm.state.value.profileName)
    }

    private val dentist = CalendarEvent(
        "Dentiste",
        now + Duration.ofHours(4),
        now + Duration.ofHours(5),
        allDay = false
    )

    @Test
    fun `agenda line shows the next event once opted in`() = runTest {
        calendar.events = listOf(dentist)
        settings.update { it.copy(calendarOptIn = true) }

        assertEquals(
            NextEventLine("Dentiste", EventDay.TODAY, LocalTime.of(13, 15)),
            vm().state.first { it.nextEvent != null }.nextEvent
        )
    }

    @Test
    fun `agenda line hidden without opt-in`() = runTest {
        calendar.events = listOf(dentist)

        assertEquals(null, vm().state.value.nextEvent)
    }

    @Test
    fun `agenda line refreshed on resume`() = runTest {
        settings.update { it.copy(calendarOptIn = true) }
        val vm = vm()
        // Abonné sans laisser passer le temps : seule la reprise relit l'agenda.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }

        calendar.events = listOf(dentist)
        vm.onResume()

        assertEquals("Dentiste", vm.state.value.nextEvent?.title)
    }

    @Test
    fun `profiles sheet opens and closes`() {
        val vm = vm()

        vm.onShowProfiles()
        assertEquals(Overlay.Profiles, vm.overlay.value)

        vm.onManageProfiles()
        assertEquals(Overlay.ProfileManager, vm.overlay.value)
    }

    @Test
    fun `home state shows clock time`() {
        assertEquals(LocalTime.of(9, 15), vm().state.value.time) // Europe/Paris
    }

    @Test
    fun `time is truncated to the minute`() {
        assertEquals(
            LocalTime.of(9, 15),
            vm(Instant.parse("2026-12-21T08:15:42Z")).state.value.time
        )
    }

    @Test
    fun `drawer and favorites management open and close`() {
        val vm = vm()

        vm.onOpenDrawer()
        assertEquals(Overlay.Drawer, vm.overlay.value)
        vm.onManageFavorites()
        assertEquals(Overlay.ManageFavorites, vm.overlay.value)
        vm.onCloseOverlay()
        assertEquals(Overlay.None, vm.overlay.value)
    }

    @Test
    fun `settings open on the list, then on a page, and back to the list`() {
        val vm = vm()

        vm.onOpenSettings()
        assertEquals(Overlay.Settings(), vm.overlay.value)
        vm.onOpenSettings(SettingsPage.SEARCH)
        assertEquals(Overlay.Settings(SettingsPage.SEARCH), vm.overlay.value)
        vm.onOpenSettings(null)
        assertEquals(Overlay.Settings(), vm.overlay.value)
    }

    @Test
    fun `favorites are sorted by usage, most used last`() = runTest {
        favorite(b, a)
        events.record(LaunchEvent(a.key, now))

        val state = vm().state.first { it.favorites.size == 2 }

        assertEquals(listOf(b, a), state.favorites.map { it.app })
    }

    @Test
    fun `each home row launches with its origin`() {
        val vm = vm()

        vm.onFavoriteClick(a.key)
        vm.onDockClick(a.key)
        vm.onFrequentClick(b.key)

        assertEquals(
            listOf(
                a.key to LaunchOrigin.FAVORITE,
                a.key to LaunchOrigin.DOCK,
                b.key to LaunchOrigin.FREQUENT
            ),
            launcher.launched
        )
    }

    @Test
    fun `app under pause asks for the pause instead of launching`() = runTest {
        pauseRules.set(PauseRule(a.key, active = true))

        vm().onFavoriteClick(a.key)

        assertEquals(emptyList<Any>(), launcher.launched)
        assertEquals(listOf(Triple(a.key, LaunchOrigin.FAVORITE, Duration.ofSeconds(5))), pauses)
    }

    @Test
    fun `frequent app can become a favorite`() = runTest {
        events.record(LaunchEvent(b.key, now))
        val vm = vm()
        assertEquals(listOf(b), vm.state.first { it.frequent.isNotEmpty() }.frequent)

        vm.onAddFavorite(b.key)

        val state = vm.state.first { it.favorites.isNotEmpty() }
        assertEquals(listOf(b), state.favorites.map { it.app })
        assertEquals(emptyList<InstalledApp>(), state.frequent)
    }

    @Test
    fun `removed favorite disappears at once and undo brings it back`() = runTest {
        favorite(a, b)
        val vm = vm()
        vm.state.first { it.favorites.size == 2 }

        vm.onRemoveFavorite(a.key)
        assertEquals(listOf(b), vm.state.first { it.favorites.size == 1 }.favorites.map { it.app })
        assertEquals(a, vm.pendingRemoval.first { it != null })

        vm.onUndoRemove()
        assertEquals(2, vm.state.first { it.favorites.size == 2 }.favorites.size)
    }

    @Test
    fun `urgent notification of a favorite shows under it`() = runTest {
        favorite(a)
        notifications.items.value = listOf(message("n1", a, 1), message("n2", a, 2))

        val preview = vm().state.first { it.previews.isNotEmpty() }.previews.getValue(a.key)

        assertEquals("n2", preview.latest.key)
        assertEquals(2, preview.count)
    }

    @Test
    fun `no preview while the setting is off`() = runTest {
        favorite(a)
        notifications.items.value = listOf(message("n1", a, 1))
        settings.update { it.copy(notificationPreviews = false) }

        val vm = vm()

        assertEquals(emptyMap<AppKey, Any>(), vm.state.first { it.favorites.isNotEmpty() }.previews)
    }

    @Test
    fun `no preview once Android cuts the access`() = runTest {
        favorite(a)
        notifications.items.value = listOf(message("n1", a, 1))
        notifications.connected.value = false

        val vm = vm()

        assertEquals(emptyMap<AppKey, Any>(), vm.state.first { it.favorites.isNotEmpty() }.previews)
    }

    @Test
    fun `tapping the preview opens its sheet, Open opens the latest notification`() = runTest {
        favorite(a)
        notifications.items.value = listOf(message("n1", a, 1), message("n2", a, 2))
        val vm = vm()
        vm.state.first { it.previews.isNotEmpty() }

        vm.onShowNotification(a.key)
        assertEquals(Overlay.Notification(a.key), vm.overlay.value)

        vm.onOpenNotification(a.key)
        assertEquals(listOf("n2"), notifications.opened)
        assertEquals(Overlay.None, vm.overlay.value)
    }

    @Test
    fun `reply goes to the latest notification and closes the sheet`() = runTest {
        favorite(a)
        notifications.items.value = listOf(message("n1", a, 1), message("n2", a, 2))
        val vm = vm()
        vm.state.first { it.previews.isNotEmpty() }
        vm.onShowNotification(a.key)

        vm.onReply(a.key, "J'arrive")

        assertEquals(listOf("n2" to "J'arrive"), notifications.replies)
        assertEquals(Overlay.None, vm.overlay.value)
        assertEquals(ReplyStatus.Sent("Awa Koné"), vm.replyStatus.value)
    }

    @Test
    fun `failed reply keeps the sheet open`() = runTest {
        favorite(a)
        notifications.items.value = listOf(message("n1", a, 1).copy(canReply = false))
        val vm = vm()
        vm.state.first { it.previews.isNotEmpty() }
        vm.onShowNotification(a.key)

        vm.onReply(a.key, "J'arrive")

        assertEquals(Overlay.Notification(a.key), vm.overlay.value)
        assertEquals(ReplyStatus.Failed, vm.replyStatus.value)
    }

    @Test
    fun `after 18 00 the summary counts non urgent notifications per app, system apps unnamed`() =
        runTest {
            notifications.items.value = listOf(
                promo("p1", a),
                promo("p2", a),
                promo("p3", b),
                message("m", b, 4),
                promo("s", app("android"))
            )

            val vm = vm(EVENING)
            val summary = vm.state.first { it.summary != null }

            assertEquals(4, summary.summary!!.count)
            assertEquals(
                listOf(SummaryEntry("A", 2), SummaryEntry("B", 1), SummaryEntry(null, 1)),
                summary.summaryApps
            )
        }

    @Test
    fun `no summary before 18 00`() = runTest {
        favorite(a)
        notifications.items.value = listOf(promo("p1", a))

        assertEquals(null, vm().state.first { it.favorites.isNotEmpty() }.summary)
    }

    @Test
    fun `clear summary dismisses non urgent notifications only`() = runTest {
        notifications.items.value = listOf(promo("p1", a), message("m", b, 4))
        val vm = vm(EVENING)
        vm.state.first { it.summary != null }
        vm.onShowSummary()

        vm.onClearSummary()

        assertEquals(listOf("m"), notifications.items.value.map { it.key })
        assertEquals(Overlay.None, vm.overlay.value)
    }

    @Test
    fun `clear dismisses every notification of the app`() = runTest {
        favorite(a, b)
        notifications.items.value =
            listOf(message("n1", a, 1), message("n2", a, 2), message("n3", b, 3))
        val vm = vm()
        vm.state.first { it.previews.isNotEmpty() }

        vm.onDismissNotifications(a.key)

        assertEquals(listOf("n3"), notifications.items.value.map { it.key })
    }

    @Test
    fun `space is kept for previews so the dock is never squeezed`() = runTest {
        val apps = (1..7).map { app("F$it") }
        catalog.apps.value = apps
        favorite(*apps.toTypedArray())
        val vm = vm()
        // Six lignes de favoris tiennent, avec moins d'un aperçu de marge.
        vm.onFavoritesArea(
            EvenstarRules.FREQUENT_ROW_HEIGHT_DP + EvenstarRules.ALL_APPS_ROW_HEIGHT_DP +
                6 * EvenstarRules.FAVORITE_ROW_HEIGHT_DP + MARGIN_DP,
            1f
        )
        assertEquals(6, vm.state.first { it.favorites.isNotEmpty() }.favorites.size)

        notifications.items.value = listOf(message("n1", apps.first(), 1))

        assertEquals(5, vm.state.first { it.previews.isNotEmpty() }.favorites.size)
    }

    private companion object {
        const val MARGIN_DP = 8f

        // 18:30 à Paris.
        val EVENING: Instant = Instant.parse("2026-12-21T17:30:00Z")
    }
}
