package app.evenstar.domain.search.settings

import app.evenstar.domain.fakes.InMemorySettingsStore
import app.evenstar.domain.search.SystemSettingResult
import app.evenstar.domain.settings.Settings
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SystemSettingSearchProviderTest {
    private val wifi = SystemSettingEntry("wifi", "Wi-Fi", listOf("internet", "réseau"))
    private val display = SystemSettingEntry("display", "Affichage", listOf("luminosité", "écran"))
    private val catalog = SystemSettingsCatalog { listOf(wifi, display) }

    private fun found(query: String, optIn: Boolean = true): List<SystemSettingEntry> {
        var entries = emptyList<SystemSettingEntry>()
        runTest {
            entries = SystemSettingSearchProvider(
                catalog,
                InMemorySettingsStore(Settings(systemSettingsOptIn = optIn))
            ).search(query).map { (it as SystemSettingResult).entry }
        }
        return entries
    }

    @Test
    fun `wi finds Wi-Fi`() {
        assertEquals(listOf(wifi), found("wi"))
    }

    @Test
    fun `lumi finds Affichage through its keywords`() {
        assertEquals(listOf(display), found("lumi"))
    }

    @Test
    fun `opt-in off returns nothing`() {
        assertEquals(emptyList<SystemSettingEntry>(), found("wi", optIn = false))
    }
}
