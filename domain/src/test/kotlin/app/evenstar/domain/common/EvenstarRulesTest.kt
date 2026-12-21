package app.evenstar.domain.common

import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Test

class EvenstarRulesTest {
    @Test
    fun `favorites bounds match spec`() {
        assertEquals(5, EvenstarRules.FAVORITES_MIN)
        assertEquals(10, EvenstarRules.FAVORITES_MAX)
    }

    @Test
    fun `pause cap is 30 seconds`() = assertEquals(Duration.ofSeconds(30), EvenstarRules.PAUSE_MAX)
}
