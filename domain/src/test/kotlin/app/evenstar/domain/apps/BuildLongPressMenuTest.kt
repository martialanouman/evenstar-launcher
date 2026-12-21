package app.evenstar.domain.apps

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeAppShortcuts
import app.evenstar.domain.fakes.FakeHomeRole
import app.evenstar.domain.fakes.InMemoryFavoriteStore
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildLongPressMenuTest {
    private val app = InstalledApp(AppKey("pkg.maps", "Main", UserProfileKind.PERSONAL), "Maps")
    private val shortcut = AppShortcut("home", "Domicile", app.key)
    private val shortcuts = FakeAppShortcuts(mapOf(app.key to listOf(shortcut)))
    private val role = FakeHomeRole()
    private val favorites = InMemoryFavoriteStore()
    private val build = BuildLongPressMenu(shortcuts, role, favorites)

    @Test
    fun `shortcuts hidden when not default home`() = runTest {
        role.defaultHome = false

        assertEquals(emptyList<AppShortcut>(), build(app, DEFAULT_PROFILE_ID).shortcuts)
    }

    @Test
    fun `shortcuts listed when host permission granted`() = runTest {
        assertEquals(listOf(shortcut), build(app, DEFAULT_PROFILE_ID).shortcuts)
    }

    @Test
    fun `menu says remove when already favorite`() = runTest {
        assertFalse(build(app, DEFAULT_PROFILE_ID).isFavorite)

        favorites.add(app.key, DEFAULT_PROFILE_ID, Instant.EPOCH)

        assertTrue(build(app, DEFAULT_PROFILE_ID).isFavorite)
    }

    @Test
    fun `system app cannot be uninstalled`() = runTest {
        assertTrue(build(app, DEFAULT_PROFILE_ID).canUninstall)
        assertFalse(build(app.copy(isSystem = true), DEFAULT_PROFILE_ID).canUninstall)
    }
}
