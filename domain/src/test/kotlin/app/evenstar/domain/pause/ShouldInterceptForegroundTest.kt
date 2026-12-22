package app.evenstar.domain.pause

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryPauseEventStore
import app.evenstar.domain.fakes.InMemoryPauseRuleStore
import app.evenstar.domain.fakes.InMemorySettingsStore
import app.evenstar.domain.settings.Settings
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShouldInterceptForegroundTest {
    private val facebook = AppKey("pkg.facebook", "Main", UserProfileKind.PERSONAL)
    private val now = Instant.parse("2026-12-21T10:00:00Z")
    private val rules = InMemoryPauseRuleStore(listOf(PauseRule(facebook, active = true)))
    private val events = InMemoryPauseEventStore()
    private val clock = FakeClock(now)
    private val intercept = ShouldInterceptForeground(
        rules,
        PauseGate(rules, events, InMemorySettingsStore(Settings(pauseBaseDelaySeconds = 5)), clock),
        ownPackage = "app.evenstar.launcher"
    )

    @Test
    fun `app with rule opened outside Evenstar is intercepted`() = runTest {
        assertEquals(Interception(facebook, Duration.ofSeconds(5)), intercept("pkg.facebook"))
    }

    @Test
    fun `app without rule is not intercepted`() = runTest {
        assertNull(intercept("pkg.notes"))
    }

    @Test
    fun `Evenstar itself is never intercepted`() = runTest {
        rules.set(
            PauseRule(
                AppKey("app.evenstar.launcher", "Main", UserProfileKind.PERSONAL),
                active = true
            )
        )

        assertNull(intercept("app.evenstar.launcher"))
    }

    @Test
    fun `running session is not interrupted`() = runTest {
        events.record(
            PauseEvent(facebook, now - Duration.ofMinutes(2), PauseOutcome.OPENED, "Répondre", 10)
        )

        assertNull(intercept("pkg.facebook"))
    }

    @Test
    fun `same package repeated events trigger once`() = runTest {
        intercept("pkg.facebook")

        assertNull(intercept("pkg.facebook"))
    }

    @Test
    fun `coming back after another app triggers again`() = runTest {
        intercept("pkg.facebook")
        intercept("app.evenstar.launcher")

        assertEquals(facebook, intercept("pkg.facebook")?.key)
    }
}
