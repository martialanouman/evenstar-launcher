package app.evenstar.launcher.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.evenstar.domain.apps.LaunchApp
import app.evenstar.domain.apps.LaunchOrigin
import app.evenstar.domain.common.ExternalActions
import app.evenstar.domain.search.AppResult
import app.evenstar.domain.search.CalcResult
import app.evenstar.domain.search.ContactResult
import app.evenstar.domain.search.ConversionResult
import app.evenstar.domain.search.HistoryResult
import app.evenstar.domain.search.KeywordResult
import app.evenstar.domain.search.Search
import app.evenstar.domain.search.SearchResult
import app.evenstar.domain.search.SectionResults
import app.evenstar.domain.search.SystemSettingResult
import app.evenstar.domain.search.WebResult
import app.evenstar.domain.search.contacts.Contact
import app.evenstar.domain.search.history.RecordSearch
import app.evenstar.launcher.ui.WhileUiSubscribed
import app.evenstar.launcher.ui.pause.PauseRequester
import app.evenstar.launcher.ui.pause.orPause
import java.math.BigDecimal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SearchViewModel(
    search: Search,
    private val launchApp: LaunchApp,
    private val externalActions: ExternalActions,
    private val recordSearch: RecordSearch,
    private val pause: PauseRequester
) : ViewModel() {
    private val query = MutableStateFlow("")

    val results: StateFlow<List<SectionResults>> =
        search(query).stateIn(viewModelScope, WhileUiSubscribed, emptyList())

    fun onQueryChange(text: String) {
        query.value = text
    }

    /** Une recherche passée remplit le champ : c'est l'écran qui s'en charge. */
    fun onResultClick(result: SearchResult) {
        if (result is HistoryResult) return
        val text = query.value
        viewModelScope.launch { recordSearch(text) }
        when (result) {
            is HistoryResult -> Unit
            is AppResult -> viewModelScope.launch {
                launchApp.orPause(result.app.key, LaunchOrigin.SEARCH, pause)
            }
            is WebResult -> externalActions.webSearch(result.query)
            is KeywordResult -> externalActions.openKeyword(result.keyword.template, result.query)
            is CalcResult -> copy(result.value)
            is ConversionResult -> copy(result.conversion.result)
            is ContactResult -> externalActions.openContact(result.contact.id)
            is SystemSettingResult -> externalActions.openSystemSetting(result.entry.id)
        }
    }

    /** Action secondaire d'un contact : un SMS plutôt qu'un appel. */
    fun onMessage(contact: Contact) {
        val text = query.value
        viewModelScope.launch { recordSearch(text) }
        externalActions.sms(contact.phone)
    }

    private fun copy(value: BigDecimal) =
        externalActions.copyToClipboard(formatNumber(value, grouping = false))

    /** Entrée : action principale du premier résultat. */
    fun onSubmit() {
        if (query.value.isBlank()) return
        results.value.firstOrNull()?.results?.firstOrNull()?.let(::onResultClick)
    }
}
