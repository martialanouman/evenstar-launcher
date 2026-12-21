package app.evenstar.domain.settings

import java.time.LocalTime
import kotlin.math.abs
import kotlin.math.min
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LivingTintTest {
    private fun distance(a: Hue, b: Hue): Float {
        val d = abs(a.degrees - b.degrees)
        return min(d, 360f - d)
    }

    @Test
    fun `night is blue, noon is amber`() {
        assertEquals(Hue(235f), tintAt(LocalTime.MIDNIGHT))
        assertEquals(Hue(35f), tintAt(LocalTime.NOON))
    }

    @Test
    fun `tint changes by 15 minute steps`() {
        assertEquals(tintAt(LocalTime.of(9, 0)), tintAt(LocalTime.of(9, 14)))
        assertTrue(tintAt(LocalTime.of(9, 0)) != tintAt(LocalTime.of(9, 15)))
    }

    @Test
    fun `continuous across midnight`() {
        assertTrue(distance(tintAt(LocalTime.of(23, 59)), tintAt(LocalTime.MIDNIGHT)) < 5f)
    }

    @Test
    fun `stays within the circle`() {
        (0 until 24 * 60 step 15).map { tintAt(LocalTime.MIN.plusMinutes(it.toLong())) }
            .forEach { assertTrue(it.degrees in 0f..<360f) }
    }
}
