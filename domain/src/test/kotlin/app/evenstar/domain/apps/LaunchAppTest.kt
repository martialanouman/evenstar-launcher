package app.evenstar.domain.apps

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryLaunchEventStore
import app.evenstar.domain.fakes.RecordingAppLauncher
import app.evenstar.domain.usage.LaunchEvent
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LaunchAppTest {
    @Test
    fun `launch records event with clock time and starts app`() = runTest {
        val now = Instant.parse("2026-12-21T10:00:00Z")
        val launcher = RecordingAppLauncher()
        val store = InMemoryLaunchEventStore()
        val key = AppKey("pkg.notes", "Main", UserProfileKind.PERSONAL)

        LaunchApp(launcher, store, FakeClock(now))(key, LaunchOrigin.DRAWER)

        assertEquals(listOf(key to LaunchOrigin.DRAWER), launcher.launched)
        assertEquals(listOf(LaunchEvent(key, now)), store.events.value)
    }
}
