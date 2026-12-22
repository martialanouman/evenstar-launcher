package app.evenstar.domain.pause

import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Test

class PauseDelayPolicyTest {
    private val base = Duration.ofSeconds(5)

    @Test
    fun `delay grows by 2 s per opening today`() {
        assertEquals(Duration.ofSeconds(11), PauseDelayPolicy.delayFor(3, base))
    }

    @Test
    fun `delay is capped at 30 s`() {
        assertEquals(Duration.ofSeconds(30), PauseDelayPolicy.delayFor(20, base))
    }
}
