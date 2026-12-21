package app.evenstar.launcher.adapter.safety

import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.fakes.InMemoryCrashLog
import app.evenstar.domain.safety.CrashLoopDetector
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class CrashHandlerTest {
    private val now = Instant.parse("2026-12-21T10:00:00Z")
    private val log = InMemoryCrashLog()
    private val error = IllegalStateException("boom")
    private val forwarded = mutableListOf<Throwable>()

    @Test
    fun `records the crash then forwards to the previous handler`() {
        val handler =
            CrashHandler(CrashLoopDetector(log, FakeClock(now))) { _, e -> forwarded += e }

        handler.uncaughtException(Thread.currentThread(), error)

        assertEquals(listOf(now), log.crashes())
        assertEquals(listOf<Throwable>(error), forwarded)
    }
}
