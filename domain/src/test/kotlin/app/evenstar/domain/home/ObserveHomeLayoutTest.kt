package app.evenstar.domain.home

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeAppCatalog
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryFavoriteStore
import app.evenstar.domain.fakes.InMemoryLaunchEventStore
import app.evenstar.domain.fakes.InMemorySettingsStore
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import app.evenstar.domain.usage.LaunchEvent
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveHomeLayoutTest {
    private val clock = FakeClock(Instant.parse("2026-12-21T09:00:00Z"))
    private val a = InstalledApp(AppKey("pkg.a", "Main", UserProfileKind.PERSONAL), "A")
    private val b = InstalledApp(AppKey("pkg.b", "Main", UserProfileKind.PERSONAL), "B")
    private val favorites = InMemoryFavoriteStore()
    private val events = InMemoryLaunchEventStore()
    private val settings = InMemorySettingsStore()
    private val observe = ObserveHomeLayout(
        FakeAppCatalog(listOf(a, b)),
        favorites,
        events,
        clock,
        settings
    ) { mapOf(DockRole.PHONE to "pkg.a") }

    @Test
    fun `layout counts only launches within the usage window`() = runTest {
        favorites.add(a.key, DEFAULT_PROFILE_ID, clock.now())
        favorites.add(b.key, DEFAULT_PROFILE_ID, clock.now())
        events.record(LaunchEvent(a.key, clock.now() - Duration.ofDays(31)))
        events.record(LaunchEvent(b.key, clock.now() - Duration.ofDays(1)))

        val layout = observe(flowOf(480f), flowOf(1f)).first()

        assertEquals(listOf(a to 0, b to 1), layout.favorites.map { it.app to it.score })
    }

    @Test
    fun `dock follows the setting`() = runTest {
        val layout = observe(flowOf(800f), flowOf(1f))
        assertEquals(listOf(DockApp(DockRole.PHONE, a)), layout.first().dock)

        settings.update { it.copy(dockEnabled = false) }

        assertEquals(null, layout.first().dock)
    }
}
