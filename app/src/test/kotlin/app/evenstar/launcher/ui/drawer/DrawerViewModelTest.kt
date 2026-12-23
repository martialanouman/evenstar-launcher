package app.evenstar.launcher.ui.drawer

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.apps.LaunchApp
import app.evenstar.domain.apps.LaunchOrigin
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.drawer.BuildDrawerSections
import app.evenstar.domain.fakes.FakeAppCatalog
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryFavoriteStore
import app.evenstar.domain.fakes.InMemoryLaunchEventStore
import app.evenstar.domain.fakes.RecordingAppLauncher
import app.evenstar.domain.fakes.activeProfile
import app.evenstar.domain.fakes.noPauseGate
import app.evenstar.domain.favorites.AddFavorite
import app.evenstar.domain.favorites.RemoveFavorite
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import app.evenstar.domain.usage.LaunchEvent
import app.evenstar.launcher.ui.pause.PauseRequester
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class DrawerViewModelTest {
    private val catalog = FakeAppCatalog()
    private val launcher = RecordingAppLauncher()
    private val clock = FakeClock(Instant.parse("2026-12-21T10:00:00Z"))
    private val store = InMemoryLaunchEventStore()
    private val favorites = InMemoryFavoriteStore()

    // Le délai d'annulation n'avance jamais : le retrait reste en attente.
    private val removeFavorite = RemoveFavorite(favorites, activeProfile(), TestScope())
    private val vm by lazy {
        DrawerViewModel(
            catalog,
            store,
            favorites,
            activeProfile(),
            LaunchApp(launcher, store, noPauseGate(clock), clock),
            AddFavorite(favorites, clock, activeProfile()),
            removeFavorite,
            BuildDrawerSections(),
            PauseRequester { _, _, _ -> }
        )
    }

    private fun app(label: String) =
        InstalledApp(AppKey("pkg.$label", "Main", UserProfileKind.PERSONAL), label)

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `state groups catalog apps`() = runTest {
        catalog.apps.value = listOf(app("Zoom"), app("Agenda"))

        val state = vm.state.first { it.content.sections.isNotEmpty() }

        assertEquals(listOf('A', 'Z'), state.content.sections.map { it.letter })
    }

    @Test
    fun `state follows catalog changes`() = runTest {
        catalog.apps.value = listOf(app("Agenda"))
        vm.state.first { it.content.sections.isNotEmpty() }

        catalog.apps.value = listOf(app("Agenda"), app("Notes"))

        assertEquals(
            listOf('A', 'N'),
            vm.state.first {
                it.content.sections.size == 2
            }.content.sections.map { it.letter }
        )
    }

    @Test
    fun `click launches with DRAWER origin and records it`() {
        val key = app("Notes").key

        vm.onAppClick(key)

        assertEquals(listOf(key to LaunchOrigin.DRAWER), launcher.launched)
        assertEquals(listOf(LaunchEvent(key, clock.now())), store.events.value)
    }

    @Test
    fun `recents show last opened apps newest first`() = runTest {
        catalog.apps.value = listOf(app("Agenda"), app("Notes"), app("Zoom"))
        vm.onAppClick(app("Notes").key)
        clock.advanceBy(Duration.ofSeconds(1))
        vm.onAppClick(app("Zoom").key)

        val state = vm.state.first { it.content.recents.size == 2 }

        assertEquals(listOf("Zoom", "Notes"), state.content.recents.map { it.label })
    }

    @Test
    fun `uninstalled app disappears from recents`() = runTest {
        catalog.apps.value = listOf(app("Agenda"), app("Notes"))
        vm.onAppClick(app("Notes").key)
        vm.state.first { it.content.recents.isNotEmpty() }

        catalog.apps.value = listOf(app("Agenda"))

        assertEquals(
            emptyList<InstalledApp>(),
            vm.state.first {
                it.content.sections.size == 1
            }.content.recents
        )
    }

    @Test
    fun `star adds a favorite`() = runTest {
        val key = app("Notes").key
        vm.state.first()

        vm.onToggleFavorite(key)

        assertEquals(setOf(key), vm.state.first { it.favorites.isNotEmpty() }.favorites)
    }

    @Test
    fun `star on a favorite removes it, star again undoes`() = runTest {
        val key = app("Notes").key
        favorites.add(key, DEFAULT_PROFILE_ID, clock.now())
        vm.state.first { it.favorites.isNotEmpty() }

        vm.onToggleFavorite(key)
        vm.state.first { it.favorites.isEmpty() }
        assertEquals(key, removeFavorite.pending.value)

        vm.onToggleFavorite(key)
        assertEquals(setOf(key), vm.state.first { it.favorites.isNotEmpty() }.favorites)
        assertNull(removeFavorite.pending.value)
    }
}
