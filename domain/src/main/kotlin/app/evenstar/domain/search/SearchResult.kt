package app.evenstar.domain.search

import app.evenstar.domain.apps.InstalledApp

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
