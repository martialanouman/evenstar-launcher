package app.evenstar.launcher.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.evenstar.domain.apps.LaunchApp
import app.evenstar.domain.apps.LaunchOrigin
import app.evenstar.domain.common.ExternalActions
import app.evenstar.domain.search.AppResult
import app.evenstar.domain.search.CalcResult
import app.evenstar.domain.search.ConversionResult
import app.evenstar.domain.search.Search
import app.evenstar.domain.search.SearchResult
import app.evenstar.domain.search.SectionResults
import app.evenstar.domain.search.WebResult
import app.evenstar.launcher.ui.WhileUiSubscribed
import java.math.BigDecimal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SearchViewModel(
    search: Search,
    private val launchApp: LaunchApp,
    private val externalActions: ExternalActions
) : ViewModel() {
    private val query = MutableStateFlow("")

    val results: StateFlow<List<SectionResults>> =
        search(query).stateIn(viewModelScope, WhileUiSubscribed, emptyList())

    fun onQueryChange(text: String) {
        query.value = text
    }

    fun onResultClick(result: SearchResult) {
        when (result) {
            is AppResult -> viewModelScope.launch { launchApp(result.app.key, LaunchOrigin.SEARCH) }
            is WebResult -> externalActions.webSearch(result.query)
            is CalcResult -> copy(result.value)
            is ConversionResult -> copy(result.conversion.result)
        }
    }

    private fun copy(value: BigDecimal) =
        externalActions.copyToClipboard(formatNumber(value, grouping = false))

    /** Entrée : action principale du premier résultat. */
    fun onSubmit() {
        results.value.firstOrNull()?.results?.firstOrNull()?.let(::onResultClick)
    }
}
