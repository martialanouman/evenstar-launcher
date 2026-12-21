package app.evenstar.domain.home

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DockSelectionTest {
    private val select = DockSelection()
    private val dock = listOf(
        DockApp(
            DockRole.PHONE,
            InstalledApp(AppKey("pkg.tel", "Main", UserProfileKind.PERSONAL), "Téléphone")
        )
    )

    @Test
    fun `dock hidden when fewer than 6 visible favorites`() =
        assertNull(select(dock, 5, enabled = true))

    @Test
    fun `dock shown with 6`() = assertEquals(dock, select(dock, 6, enabled = true))

    @Test
    fun `dock hidden when disabled`() = assertNull(select(dock, 10, enabled = false))
}
