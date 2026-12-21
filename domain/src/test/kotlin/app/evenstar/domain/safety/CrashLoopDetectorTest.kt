package app.evenstar.domain.safety

import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryCrashLog
import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CrashLoopDetectorTest {
    private val clock = FakeClock(Instant.parse("2026-12-21T10:00:00Z"))
    private val detector = CrashLoopDetector(InMemoryCrashLog(), clock)

    private fun crashAfter(seconds: Long) {
        clock.advanceBy(Duration.ofSeconds(seconds))
        detector.recordCrash()
    }

    @Test
    fun `two crashes within 60 s enter safe mode`() {
        crashAfter(0)
        crashAfter(60)

        assertTrue(detector.shouldEnterSafeMode())
    }

    @Test
    fun `two crashes 61 s apart do not`() {
        crashAfter(0)
        crashAfter(61)

        assertFalse(detector.shouldEnterSafeMode())
    }

    @Test
    fun `one crash does not`() {
        crashAfter(0)

        assertFalse(detector.shouldEnterSafeMode())
    }

    @Test
    fun `reset clears history`() {
        crashAfter(0)
        crashAfter(1)

        detector.reset()

        assertFalse(detector.shouldEnterSafeMode())
    }

    @Test
    fun `only crashes in the last 60 s count`() {
        crashAfter(0)
        crashAfter(170)
        crashAfter(30)

        assertTrue(detector.shouldEnterSafeMode())
    }
}
