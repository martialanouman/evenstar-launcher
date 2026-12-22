package app.evenstar.domain.search.calc

import app.evenstar.domain.search.CalcResult
import java.math.BigDecimal
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorTest {
    private fun assertEvaluates(expected: String, input: String) =
        assertEquals(0, BigDecimal(expected).compareTo(Calculator.evaluate(input)))

    @Test
    fun `evaluates arithmetic with priorities`() {
        assertEvaluates("36", "12*3")
        assertEvaluates("14", "2+3×4")
        assertEvaluates("14", "2+3x4")
        assertEvaluates("20", "(2+3)*4")
        assertEvaluates("2.5", "10 / 4")
        assertEvaluates("2.5", "10 ÷ 4")
        assertEvaluates("1024", "2^10")
        assertEvaluates("-4", "-2^2")
        assertEvaluates("-1", "2 − 3")
    }

    @Test
    fun `accepts a decimal comma`() = assertEvaluates("25", "12,5*2")

    @Test
    fun `percent divides by a hundred`() {
        assertEvaluates("0.2", "20%")
        assertEvaluates("30", "20%*150")
    }

    @Test
    fun `invalid input gives no result instead of throwing`() {
        assertNull(Calculator.evaluate("1/0"))
        assertNull(Calculator.evaluate("(("))
        assertNull(Calculator.evaluate("2+"))
        assertNull(Calculator.evaluate("1,2,3"))
        assertNull(Calculator.evaluate("0^-1"))
        assertNull(Calculator.evaluate("(".repeat(300)))
        assertNull(Calculator.evaluate("1+".repeat(150)))
    }

    @Test
    fun `only operations look like expressions`() {
        assertTrue(Calculator.looksLikeExpression("12*3"))
        assertTrue(Calculator.looksLikeExpression("20%"))
        assertFalse(Calculator.looksLikeExpression("whatsapp"))
        assertFalse(Calculator.looksLikeExpression("12"))
        assertFalse(Calculator.looksLikeExpression("5 km en kg"))
        assertFalse(Calculator.looksLikeExpression("+"))
        assertFalse(Calculator.looksLikeExpression("x"))
    }

    @Test
    fun `provider returns the result of an expression only`() = runTest {
        assertEquals(
            listOf(CalcResult(BigDecimal("36"))),
            CalcSearchProvider.search(" 12*3 ")
        )
        assertEquals(emptyList<CalcResult>(), CalcSearchProvider.search("1/0"))
        assertEquals(emptyList<CalcResult>(), CalcSearchProvider.search("gmail"))
    }
}
