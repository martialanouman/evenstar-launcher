package app.evenstar.domain.search.convert

import java.math.BigDecimal
import java.math.RoundingMode

data class Conversion(
    val value: BigDecimal,
    val from: MeasureUnit,
    val to: MeasureUnit,
    val result: BigDecimal
)

/** `<nombre> <unité> (en|to|in) <unité>` ; pour € et FCFA, l'unité d'arrivée est facultative. */
object UnitConverter {
    private val QUERY = Regex("""(-?\d+(?:[.,]\d+)?)\s*(.+?)(?:\s+(?:en|to|in)\s+(.+))?""")

    fun parse(query: String): Conversion? {
        val (number, fromName, toName) =
            QUERY.matchEntire(query.trim().lowercase())?.destructured ?: return null
        val from = MeasureUnit.find(fromName) ?: return null
        val to = (if (toName.isEmpty()) counterpart(from) else MeasureUnit.find(toName))
            ?.takeIf { it.dimension == from.dimension }
            ?: return null
        val value = BigDecimal(number.replace(',', '.'))
        val result = to.fromBase(from.toBase(value))
            .setScale(from.dimension.decimals, RoundingMode.HALF_UP)
            .stripTrailingZeros()
        return Conversion(value, from, to, result)
    }

    private fun counterpart(from: MeasureUnit): MeasureUnit? =
        MeasureUnit.entries.singleOrNull { it.dimension == Dimension.CURRENCY && it != from }
            ?.takeIf { from.dimension == Dimension.CURRENCY }
}
