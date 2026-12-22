package app.evenstar.launcher.ui.settings

import app.evenstar.domain.fakes.InMemoryKeywordStore
import app.evenstar.domain.fakes.InMemorySearchHistoryStore
import app.evenstar.domain.fakes.InMemorySettingsStore
import app.evenstar.domain.fakes.RecordingExternalActions
import app.evenstar.domain.search.history.SetSearchHistoryEnabled
import app.evenstar.domain.search.keywords.Keyword
import app.evenstar.domain.settings.Accent
import app.evenstar.domain.settings.Settings
import app.evenstar.domain.settings.WallpaperMode
import java.time.Instant
import kotlinx.coroutines.Dispatchers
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
    private val vm by lazy {
        SettingsViewModel(store, external, keywords, SetSearchHistoryEnabled(store, history))
    }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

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
    fun `wellbeing link opens the external screen`() {
        vm.onOpenWellbeing()

        assertEquals(1, external.wellbeingOpened)
    }
}
