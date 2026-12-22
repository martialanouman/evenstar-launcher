package app.evenstar.domain.search

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.search.convert.Conversion
import java.math.BigDecimal

sealed interface SearchResult {
    val score: Int
    val section: SearchSection
}

data class AppResult(val app: InstalledApp, override val score: Int) : SearchResult {
    override val section get() = SearchSection.APPS
}

data class WebResult(val query: String) : SearchResult {
    override val score get() = 0
    override val section get() = SearchSection.WEB
}

data class CalcResult(val value: BigDecimal) : SearchResult {
    override val score get() = 0
    override val section get() = SearchSection.CALC
}

data class ConversionResult(val conversion: Conversion) : SearchResult {
    override val score get() = 0
    override val section get() = SearchSection.CALC
}
