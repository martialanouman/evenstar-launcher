package app.evenstar.launcher.ui.longpress

import app.evenstar.domain.apps.AppShortcut
import app.evenstar.domain.apps.BuildLongPressMenu
import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeAppShortcuts
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.FakeHomeRole
import app.evenstar.domain.fakes.InMemoryFavoriteStore
import app.evenstar.domain.fakes.activeProfile
import app.evenstar.domain.favorites.AddFavorite
import app.evenstar.domain.favorites.RemoveFavorite
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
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

class LongPressViewModelTest {
    private val maps = InstalledApp(AppKey("pkg.maps", "Main", UserProfileKind.PERSONAL), "Maps")
    private val home = AppShortcut("home", "Domicile", maps.key)
    private val shortcuts = FakeAppShortcuts(mapOf(maps.key to listOf(home)))
    private val favorites = InMemoryFavoriteStore()
    private val removeFavorite = RemoveFavorite(favorites, activeProfile(), TestScope())
    private val uninstalled = mutableListOf<AppKey>()
    private val infos = mutableListOf<AppKey>()

    private fun vm() = LongPressViewModel(
        BuildLongPressMenu(shortcuts, FakeHomeRole(), favorites),
        shortcuts,
        AddFavorite(favorites, FakeClock(Instant.EPOCH), activeProfile()),
        removeFavorite,
        activeProfile(),
        { uninstalled += it },
        { infos += it }
    )

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `long press opens the menu, each action closes it`() {
        val vm = vm()

        vm.onLongPress(maps)
        assertEquals(listOf(home), vm.state.value?.menu?.shortcuts)
        vm.onShortcut(home)
        assertNull(vm.state.value)

        vm.onLongPress(maps)
        vm.onAppInfo()
        vm.onLongPress(maps)
        vm.onUninstall()

        assertEquals(listOf(home), shortcuts.started)
        assertEquals(listOf(maps.key), infos)
        assertEquals(listOf(maps.key), uninstalled)
        assertNull(vm.state.value)
    }

    @Test
    fun `favorite row adds, then removes with undo`() = runTest {
        val vm = vm()

        vm.onLongPress(maps)
        vm.onToggleFavorite()
        assertEquals(
            listOf(maps.key),
            favorites.favorites(DEFAULT_PROFILE_ID).first().map {
                it.key
            }
        )

        vm.onLongPress(maps)
        vm.onToggleFavorite()
        assertEquals(maps.key, removeFavorite.pending.value)
    }
}
