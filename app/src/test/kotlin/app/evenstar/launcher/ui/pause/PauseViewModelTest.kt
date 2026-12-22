package app.evenstar.launcher.ui.pause

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.apps.LaunchApp
import app.evenstar.domain.apps.LaunchOrigin
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.FakeAppCatalog
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryLaunchEventStore
import app.evenstar.domain.fakes.InMemoryPauseEventStore
import app.evenstar.domain.fakes.InMemoryPauseRuleStore
import app.evenstar.domain.fakes.InMemorySettingsStore
import app.evenstar.domain.fakes.RecordingAppLauncher
import app.evenstar.domain.fakes.RecordingPauseReminder
import app.evenstar.domain.pause.CompletePause
import app.evenstar.domain.pause.PauseCounters
import app.evenstar.domain.pause.PauseEvent
import app.evenstar.domain.pause.PauseGate
import app.evenstar.domain.pause.PauseOutcome
import app.evenstar.domain.pause.PauseRule
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class PauseViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val now = Instant.parse("2026-12-21T10:00:00Z")
    private val clock = FakeClock(now)
    private val youtube =
        InstalledApp(AppKey("pkg.youtube", "Main", UserProfileKind.PERSONAL), "YouTube")
    private val events = InMemoryPauseEventStore()
    private val launcher = RecordingAppLauncher()
    private val gate = PauseGate(
        InMemoryPauseRuleStore(listOf(PauseRule(youtube.key, active = true))),
        events,
        InMemorySettingsStore(),
        clock
    )
    private val vm = PauseViewModel(
        FakeAppCatalog(listOf(youtube)),
        PauseCounters(events, clock),
        CompletePause(events, RecordingPauseReminder(), clock),
        LaunchApp(launcher, InMemoryLaunchEventStore(), gate, clock)
    )

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun request(seconds: Long = 5) =
        vm.onPauseRequired(youtube.key, LaunchOrigin.FAVORITE, Duration.ofSeconds(seconds))

    @Test
    fun `pause shows app, delay and counters`() = runTest(dispatcher) {
        events.record(
            PauseEvent(youtube.key, now - Duration.ofHours(1), PauseOutcome.OPENED, null, 5)
        )
        events.record(
            PauseEvent(youtube.key, now - Duration.ofHours(2), PauseOutcome.GAVE_UP, null, null)
        )

        request(7)
        runCurrent()

        val state = vm.state.value!!
        assertEquals("YouTube", state.label)
        assertEquals(PauseStep.BREATHE, state.step)
        assertEquals(7, state.totalSeconds)
        assertEquals(7, state.remainingSeconds)
        assertEquals(2, state.openingNumber)
        assertEquals(1, state.gaveUpThisWeek)
    }

    @Test
    fun `countdown ends after the delay and only then lets continue`() = runTest(dispatcher) {
        request(5)
        advanceTimeBy(4_500)

        assertEquals(1, vm.state.value!!.remainingSeconds)
        vm.onContinue()
        assertEquals(PauseStep.BREATHE, vm.state.value!!.step)

        advanceTimeBy(1_000)
        assertEquals(0, vm.state.value!!.remainingSeconds)
        vm.onContinue()
        assertEquals(PauseStep.INTENTION, vm.state.value!!.step)
    }

    @Test
    fun `open records intention and duration, then launches the app`() = runTest(dispatcher) {
        request(5)
        advanceTimeBy(5_100)
        vm.onContinue()
        vm.onIntention("Me détendre")
        vm.onDuration(20)

        vm.onOpen()
        runCurrent()

        assertEquals(
            listOf(PauseEvent(youtube.key, now, PauseOutcome.OPENED, "Me détendre", 20)),
            events.events.value
        )
        assertEquals(listOf(youtube.key to LaunchOrigin.FAVORITE), launcher.launched)
        assertNull(vm.state.value)
    }

    @Test
    fun `open waits for an intention`() = runTest(dispatcher) {
        request(5)
        advanceTimeBy(5_100)
        vm.onContinue()

        vm.onOpen()
        runCurrent()

        assertEquals(emptyList<PauseEvent>(), events.events.value)
        assertEquals(PauseStep.INTENTION, vm.state.value!!.step)
    }

    @Test
    fun `giving up records it and closes the pause`() = runTest(dispatcher) {
        request(5)
        runCurrent()

        vm.onGiveUp()
        runCurrent()

        assertEquals(
            listOf(PauseEvent(youtube.key, now, PauseOutcome.GAVE_UP, null, null)),
            events.events.value
        )
        assertEquals(emptyList<Any>(), launcher.launched)
        assertNull(vm.state.value)
    }
}
