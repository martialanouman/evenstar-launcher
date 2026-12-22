package app.evenstar.domain.search

/** Sections affichées dans cet ordre ; le web reste toujours en dernier. */
enum class SearchSection { HISTORY, CALC, KEYWORDS, APPS, CONTACTS, SETTINGS, WEB }

data class SectionResults(val section: SearchSection, val results: List<SearchResult>)
