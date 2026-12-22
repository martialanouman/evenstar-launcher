package app.evenstar.domain.search.contacts

import app.evenstar.domain.permissions.PermissionStatus

interface ContactsSource {
    fun permission(): PermissionStatus

    suspend fun loadAll(): List<Contact>
}
