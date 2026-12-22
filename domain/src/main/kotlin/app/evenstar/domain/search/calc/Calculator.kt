package app.evenstar.domain.search.calc

import app.evenstar.domain.common.EvenstarRules
import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.absoluteValue

/** Calcul tapé dans la recherche : `+ − × x ÷ * / ( ) ^ %`, virgule ou point décimal. */
object Calculator {
    private const val OPERATORS = "+-−*×xX/÷^%"
    private val EXPRESSION = Regex("""[\d\s.,()+\-−*×xX/÷^%]+""")

    /** Chiffres et au moins une opération, sans lettre : « 12 » ou « whatsapp » n'en sont pas. */
    fun looksLikeExpression(input: String): Boolean = input.matches(EXPRESSION) &&
        input.any { it in '0'..'9' } &&
        input.any { it in OPERATORS }

    /** Saisie invalide, division par zéro ou nombre démesuré → null. */
    fun evaluate(input: String): BigDecimal? {
        if (input.length > EvenstarRules.CALC_MAX_LENGTH) return null
        val value = try {
            Parser(input).parse().stripTrailingZeros()
        } catch (_: ArithmeticException) {
            return null
        } catch (_: IllegalArgumentException) {
            return null // Syntaxe, y compris NumberFormatException.
        }
        val digits = (value.precision() - value.scale()).absoluteValue
        return value.takeIf { digits <= EvenstarRules.CALC_MAX_DIGITS }
    }
}

/** Descente récursive ; priorités : signe < × ÷ < puissance (à droite) < pourcentage. */
private class Parser(private val text: String) {
    private val math = MathContext.DECIMAL64
    private var pos = 0

    fun parse(): BigDecimal = expression().also { require(!more()) }

    private fun expression(): BigDecimal {
        var value = term()
        while (true) {
            value = when {
                eat("+") -> value.add(term(), math)
                eat("-−") -> value.subtract(term(), math)
                else -> return value
            }
        }
    }

    private fun term(): BigDecimal {
        var value = unary()
        while (true) {
            value = when {
                eat("*×xX") -> value.multiply(unary(), math)
                eat("/÷") -> value.divide(unary(), math)
                else -> return value
            }
        }
    }

    // -2^2 = -4 : la puissance passe avant le signe.
    private fun unary(): BigDecimal = when {
        eat("-−") -> unary().negate()
        eat("+") -> unary()
        else -> power()
    }

    private fun power(): BigDecimal {
        val base = percent()
        return if (eat("^")) base.pow(unary().intValueExact(), math) else base
    }

    private fun percent(): BigDecimal {
        var value = primary()
        while (eat("%")) value = value.movePointLeft(2)
        return value
    }

    private fun primary(): BigDecimal {
        if (eat("(")) return expression().also { require(eat(")")) }
        val start = pos
        while (pos < text.length && (text[pos] in '0'..'9' || text[pos] in ".,")) pos++
        return BigDecimal(text.substring(start, pos).replace(',', '.'))
    }

    private fun more(): Boolean {
        while (pos < text.length && text[pos].isWhitespace()) pos++
        return pos < text.length
    }

    private fun eat(chars: String): Boolean = (more() && text[pos] in chars).also { if (it) pos++ }
}
