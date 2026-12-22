package app.evenstar.launcher.ui.search

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

/** Format français (32 797,85) ; sans séparateur de milliers pour le texte copié. */
fun formatNumber(value: BigDecimal, grouping: Boolean = true): String =
    NumberFormat.getInstance(Locale.FRENCH).apply {
        maximumFractionDigits = value.scale().coerceAtLeast(0)
        isGroupingUsed = grouping
    }.format(value)
