package app.evenstar.domain.contracts

import app.evenstar.domain.pause.PauseSchedule
import app.evenstar.domain.profiles.ManualProfileChoice
import app.evenstar.domain.settings.Accent
import app.evenstar.domain.settings.Settings
import app.evenstar.domain.settings.SettingsStore
import app.evenstar.domain.settings.ThemeMode
import app.evenstar.domain.settings.WallpaperMode
import java.time.LocalDateTime
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Contrat de [SettingsStore], exécuté contre le fake et contre DataStore. */
abstract class SettingsStoreContract {
    protected abstract fun newStore(): SettingsStore

    @Test
    fun `defaults when empty`() = runTest {
        assertEquals(Settings(), newStore().settings.first())
    }

    @Test
    fun `update persists`() = runTest {
        val store = newStore()
        val changed = Settings(
            theme = ThemeMode.LIGHT,
            accent = Accent.SKY,
            wallpaper = WallpaperMode.LIVING,
            textScale = 1.1f,
            dockEnabled = false,
            pauseBaseDelaySeconds = 10,
            pauseSchedule = PauseSchedule.EVENING,
            notificationPreviews = true,
            manualProfile = ManualProfileChoice(3, LocalDateTime.of(2026, 12, 21, 19, 0)),
            profilesAutomatic = false,
            calendarOptIn = true,
            onboardingDone = true
        )

        store.update { changed }

        assertEquals(changed, store.settings.first())
    }

    @Test
    fun `manual profile can be cleared`() = runTest {
        val store = newStore()
        store.update { it.copy(manualProfile = ManualProfileChoice(3, LocalDateTime.MIN)) }
        store.update { it.copy(manualProfile = null) }

        assertEquals(null, store.settings.first().manualProfile)
    }

    @Test
    fun `concurrent updates do not lose writes`() = runTest {
        val store = newStore()

        listOf(
            async { store.update { it.copy(accent = Accent.MINT) } },
            async { store.update { it.copy(dockEnabled = false) } }
        ).awaitAll()

        assertEquals(Settings(accent = Accent.MINT, dockEnabled = false), store.settings.first())
    }
}
