package app.evenstar.domain.search.convert

import java.math.BigDecimal
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UnitConverterTest {
    private fun assertConverts(expected: String, query: String) =
        assertEquals(0, BigDecimal(expected).compareTo(UnitConverter.parse(query)?.result))

    @Test
    fun `converts units of the same dimension`() {
        assertConverts("7.456", "12 km en mi")
        assertConverts("32", "0 °C en °F")
        assertConverts("37", "98,6 f en c")
        assertConverts("27.778", "100 km/h en m/s")
        assertConverts("1000", "1 l en ml")
        assertConverts("2.205", "1 kg to lb")
        assertConverts("30.48", "12 in in cm")
    }

    @Test
    fun `euro and FCFA convert both ways, target optional`() {
        assertConverts("32797.85", "50 €")
        assertConverts("32797.85", "50€")
        assertConverts("32797.85", "50 eur")
        assertConverts("15.24", "10000 fcfa en €")
        assertConverts("15.24", "10000 FCFA")
    }

    @Test
    fun `keeps the parsed units`() {
        val conversion = UnitConverter.parse("12 KM en MI")!!

        assertEquals(MeasureUnit.KILOMETER, conversion.from)
        assertEquals(MeasureUnit.MILE, conversion.to)
        assertEquals(0, BigDecimal(12).compareTo(conversion.value))
    }

    @Test
    fun `nonsense gives no conversion`() {
        assertNull(UnitConverter.parse("5 km en kg"))
        assertNull(UnitConverter.parse("5 km"))
        assertNull(UnitConverter.parse("12 km en"))
        assertNull(UnitConverter.parse("5 zorg en km"))
        assertNull(UnitConverter.parse("whatsapp"))
        assertNull(UnitConverter.parse("12*3"))
    }

    @Test
    fun `provider wraps the conversion`() = runTest {
        assertEquals(1, ConversionSearchProvider.search("50 €").size)
        assertEquals(emptyList<Any>(), ConversionSearchProvider.search("gmail"))
    }
}
