package app.evenstar.domain.search.settings

import app.evenstar.domain.search.FuzzyMatcher
import app.evenstar.domain.search.SearchProvider
import app.evenstar.domain.search.SearchResult
import app.evenstar.domain.search.SystemSettingResult
import app.evenstar.domain.settings.SettingsStore
import kotlinx.coroutines.flow.first

/** Réglages Android, en opt-in : trouvés par leur nom ou leurs mots-clés. */
class SystemSettingSearchProvider(
    private val catalog: SystemSettingsCatalog,
    private val settings: SettingsStore
) : SearchProvider {
    override suspend fun search(query: String): List<SearchResult> {
        if (query.isBlank() || !settings.settings.first().systemSettingsOptIn) return emptyList()
        return catalog.entries().mapNotNull { entry ->
            (entry.keywords + entry.label)
                .mapNotNull { FuzzyMatcher.score(query, it) }
                .maxOrNull()
                ?.let { SystemSettingResult(entry, it) }
        }
    }
}
