package app.evenstar.domain.search.contacts

import app.evenstar.domain.permissions.PermissionStatus
import app.evenstar.domain.search.ContactResult
import app.evenstar.domain.search.FuzzyMatcher
import app.evenstar.domain.search.SearchProvider
import app.evenstar.domain.search.SearchResult
import app.evenstar.domain.settings.SettingsStore
import kotlinx.coroutines.flow.first

/**
 * Contacts, en opt-in. Chargés à la première lettre d'une session de recherche, puis filtrés en
 * mémoire ; un champ vidé termine la session.
 */
class ContactSearchProvider(
    private val source: ContactsSource,
    private val settings: SettingsStore
) : SearchProvider {
    private var loaded: List<Contact>? = null

    override suspend fun search(query: String): List<SearchResult> {
        if (query.isBlank()) {
            loaded = null
            return emptyList()
        }
        if (!settings.settings.first().contactsOptIn) return emptyList()
        if (source.permission() != PermissionStatus.GRANTED) return emptyList()
        val contacts = loaded ?: source.loadAll().also { loaded = it }
        // Un même contact synchronisé par deux comptes n'apparaît qu'une fois.
        return contacts.distinctBy { it.name to it.phone }.mapNotNull { contact ->
            FuzzyMatcher.score(query, contact.name)?.let { ContactResult(contact, it) }
        }
    }
}
