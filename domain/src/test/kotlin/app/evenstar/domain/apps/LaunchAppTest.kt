package app.evenstar.domain.apps

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryLaunchEventStore
import app.evenstar.domain.fakes.InMemoryPauseEventStore
import app.evenstar.domain.fakes.InMemoryPauseRuleStore
import app.evenstar.domain.fakes.InMemorySettingsStore
import app.evenstar.domain.fakes.RecordingAppLauncher
import app.evenstar.domain.pause.GateDecision
import app.evenstar.domain.pause.PauseGate
import app.evenstar.domain.pause.PauseRule
import app.evenstar.domain.usage.LaunchEvent
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LaunchAppTest {
    private val now = Instant.parse("2026-12-21T10:00:00Z")
    private val clock = FakeClock(now)
    private val launcher = RecordingAppLauncher()
    private val store = InMemoryLaunchEventStore()
    private val rules = InMemoryPauseRuleStore()
    private val key = AppKey("pkg.notes", "Main", UserProfileKind.PERSONAL)
    private val launchApp = LaunchApp(
        launcher,
        store,
        PauseGate(rules, InMemoryPauseEventStore(), InMemorySettingsStore(), clock),
        clock
    )

    @Test
    fun `launch records event with clock time and starts app`() = runTest {
        val result = launchApp(key, LaunchOrigin.DRAWER)

        assertEquals(GateDecision.Launch, result)
        assertEquals(listOf(key to LaunchOrigin.DRAWER), launcher.launched)
        assertEquals(listOf(LaunchEvent(key, now)), store.events.value)
    }

    @Test
    fun `app under pause is neither started nor counted`() = runTest {
        rules.set(PauseRule(key, active = true))

        val result = launchApp(key, LaunchOrigin.FAVORITE)

        assertEquals(GateDecision.ShowPause(Duration.ofSeconds(5)), result)
        assertEquals(emptyList<Pair<AppKey, LaunchOrigin>>(), launcher.launched)
        assertEquals(emptyList<LaunchEvent>(), store.events.value)
    }
}
