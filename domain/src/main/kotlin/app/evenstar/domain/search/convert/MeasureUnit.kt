package app.evenstar.domain.search.convert

import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.search.convert.Dimension.CURRENCY
import app.evenstar.domain.search.convert.Dimension.LENGTH
import app.evenstar.domain.search.convert.Dimension.MASS
import app.evenstar.domain.search.convert.Dimension.SPEED
import app.evenstar.domain.search.convert.Dimension.TEMPERATURE
import app.evenstar.domain.search.convert.Dimension.VOLUME
import java.math.BigDecimal
import java.math.MathContext

enum class Dimension(val decimals: Int = EvenstarRules.CONVERSION_DECIMALS) {
    LENGTH,
    MASS,
    VOLUME,
    TEMPERATURE,
    SPEED,
    CURRENCY(EvenstarRules.CURRENCY_DECIMALS)
}

/**
 * Table des unités : base = (valeur + offset) × factor. Bases : m, g, ml, km/h, FCFA, et °C × 9
 * pour les températures (°F = base / 5 + 32 reste exact).
 */
enum class MeasureUnit(
    val dimension: Dimension,
    private val factor: BigDecimal,
    val symbol: String,
    vararg aliases: String,
    private val offset: BigDecimal = BigDecimal.ZERO
) {
    MILLIMETER(LENGTH, BigDecimal("0.001"), "mm"),
    CENTIMETER(LENGTH, BigDecimal("0.01"), "cm"),
    METER(LENGTH, BigDecimal.ONE, "m", "mètre", "mètres"),
    KILOMETER(LENGTH, BigDecimal("1000"), "km"),
    INCH(LENGTH, BigDecimal("0.0254"), "in", "pouce", "pouces"),
    FOOT(LENGTH, BigDecimal("0.3048"), "ft", "pied", "pieds"),
    YARD(LENGTH, BigDecimal("0.9144"), "yd"),
    MILE(LENGTH, BigDecimal("1609.344"), "mi", "mile", "miles"),
    MILLIGRAM(MASS, BigDecimal("0.001"), "mg"),
    GRAM(MASS, BigDecimal.ONE, "g"),
    KILOGRAM(MASS, BigDecimal("1000"), "kg"),
    TONNE(MASS, BigDecimal("1000000"), "t"),
    OUNCE(MASS, BigDecimal("28.349523125"), "oz"),
    POUND(MASS, BigDecimal("453.59237"), "lb", "lbs"),
    MILLILITER(VOLUME, BigDecimal.ONE, "ml"),
    CENTILITER(VOLUME, BigDecimal("10"), "cl"),
    DECILITER(VOLUME, BigDecimal("100"), "dl"),
    LITER(VOLUME, BigDecimal("1000"), "l", "litre", "litres"),
    GALLON(VOLUME, BigDecimal("3785.411784"), "gal"),
    CELSIUS(TEMPERATURE, BigDecimal("9"), "°C", "c", "celsius"),
    FAHRENHEIT(TEMPERATURE, BigDecimal("5"), "°F", "f", "fahrenheit", offset = BigDecimal("-32")),
    KELVIN(TEMPERATURE, BigDecimal("9"), "K", "kelvin", offset = BigDecimal("-273.15")),
    KILOMETER_PER_HOUR(SPEED, BigDecimal.ONE, "km/h", "kmh"),
    METER_PER_SECOND(SPEED, BigDecimal("3.6"), "m/s"),
    MILE_PER_HOUR(SPEED, BigDecimal("1.609344"), "mph"),
    KNOT(SPEED, BigDecimal("1.852"), "kn", "nœud", "nœuds"),
    FCFA(CURRENCY, BigDecimal.ONE, "FCFA", "xof", "cfa", "f cfa"),
    EURO(CURRENCY, EvenstarRules.EUR_TO_XOF, "€", "eur", "euro", "euros");

    private val names = (listOf(symbol) + aliases).map { it.lowercase() }

    fun toBase(value: BigDecimal): BigDecimal = value.add(offset).multiply(factor)

    fun fromBase(base: BigDecimal): BigDecimal =
        base.divide(factor, MathContext.DECIMAL64).subtract(offset)

    companion object {
        fun find(name: String): MeasureUnit? = entries.firstOrNull { name.lowercase() in it.names }
    }
}
