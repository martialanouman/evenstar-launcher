package app.evenstar.launcher.ui.settings

import app.evenstar.domain.fakes.InMemorySettingsStore
import app.evenstar.domain.fakes.RecordingExternalActions
import app.evenstar.domain.settings.Accent
import app.evenstar.domain.settings.Settings
import app.evenstar.domain.settings.WallpaperMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class SettingsViewModelTest {
    private val store = InMemorySettingsStore()
    private val external = RecordingExternalActions()
    private val vm by lazy { SettingsViewModel(store, external) }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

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
    fun `wellbeing link opens the external screen`() {
        vm.onOpenWellbeing()

        assertEquals(1, external.wellbeingOpened)
    }
}
