package app.evenstar.domain.common

import java.text.Collator
import java.util.Locale

/** Ordre alphabétique français, insensible aux accents et à la casse. */
object FrenchCollation {
    private val collator = Collator.getInstance(Locale.FRENCH).apply { strength = Collator.PRIMARY }

    val comparator: Comparator<String> = Comparator { a, b -> collator.compare(a, b) }
}
