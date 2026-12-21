package app.evenstar.domain.home

import org.junit.Assert.assertEquals
import org.junit.Test

class ComputeFavoriteCapacityTest {
    private val capacity = ComputeFavoriteCapacity()

    @Test
    fun `capacity follows available height`() = assertEquals(10, capacity(480f, 1f))

    @Test
    fun `larger text shrinks capacity`() = assertEquals(5, capacity(480f, 2f))

    @Test
    fun `capacity has a floor`() {
        assertEquals(5, capacity(200f, 1f))
        assertEquals(5, capacity(0f, 1f))
    }

    @Test
    fun `capacity has a ceiling`() = assertEquals(10, capacity(1000f, 1f))
}
