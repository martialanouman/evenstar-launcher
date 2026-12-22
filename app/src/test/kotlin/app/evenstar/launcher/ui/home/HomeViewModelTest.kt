package app.evenstar.launcher.ui.home

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.apps.LaunchApp
import app.evenstar.domain.apps.LaunchOrigin
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeAppCatalog
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryFavoriteStore
import app.evenstar.domain.fakes.InMemoryLaunchEventStore
import app.evenstar.domain.fakes.InMemoryPauseEventStore
import app.evenstar.domain.fakes.InMemoryPauseRuleStore
import app.evenstar.domain.fakes.InMemorySettingsStore
import app.evenstar.domain.fakes.RecordingAppLauncher
import app.evenstar.domain.favorites.AddFavorite
import app.evenstar.domain.favorites.RemoveFavorite
import app.evenstar.domain.home.ObserveHomeLayout
import app.evenstar.domain.pause.PauseGate
import app.evenstar.domain.pause.PauseRule
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import app.evenstar.domain.usage.LaunchEvent
import app.evenstar.domain.usage.PurgeOldLaunchEvents
import app.evenstar.launcher.ui.pause.PauseRequester
import app.evenstar.launcher.ui.settings.SettingsPage
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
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

    // Le délai d'annulation n'avance jamais : le retrait reste en attente.
    private val removeFavorite = RemoveFavorite(favorites, TestScope())

    private fun app(label: String) =
        InstalledApp(AppKey("pkg.$label", "Main", UserProfileKind.PERSONAL), label)

    private fun vm(at: Instant = now): HomeViewModel {
        val clock = FakeClock(at)
        return HomeViewModel(
            clock,
            PurgeOldLaunchEvents(events, clock),
            ObserveHomeLayout(catalog, favorites, events, clock, InMemorySettingsStore()) {
                emptyMap()
            },
            catalog,
            LaunchApp(
                launcher,
                events,
                PauseGate(pauseRules, InMemoryPauseEventStore(), InMemorySettingsStore(), clock),
                clock
            ),
            AddFavorite(favorites, clock),
            removeFavorite,
            PauseRequester { key, origin, delay -> pauses += Triple(key, origin, delay) }
        )
    }

    private suspend fun favorite(vararg apps: InstalledApp) =
        apps.forEach { favorites.add(it.key, DEFAULT_PROFILE_ID, now) }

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
}
