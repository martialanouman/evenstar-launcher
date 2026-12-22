package app.evenstar.launcher.adapter.system

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AndroidSettingsCatalogTest {
    private val entries = AndroidSettingsCatalog(
        ApplicationProvider.getApplicationContext()
    ).entries()

    @Test
    fun `every catalog entry has an action and a label`() {
        assertTrue(entries.size >= MIN_SCREENS)
        assertTrue(entries.all { it.id.startsWith("android.") && it.label.isNotBlank() })
        assertEquals(entries.size, entries.map { it.id }.toSet().size)
    }

    private companion object {
        // La spec en prévoit une quarantaine.
        const val MIN_SCREENS = 40
    }
}
