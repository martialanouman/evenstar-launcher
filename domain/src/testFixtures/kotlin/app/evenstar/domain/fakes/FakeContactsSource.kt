package app.evenstar.domain.fakes

import app.evenstar.domain.permissions.PermissionStatus
import app.evenstar.domain.search.contacts.Contact
import app.evenstar.domain.search.contacts.ContactsSource

class FakeContactsSource(
    private val contacts: List<Contact> = emptyList(),
    var permission: PermissionStatus = PermissionStatus.GRANTED
) : ContactsSource {
    var loads = 0
        private set

    override fun permission() = permission

    override suspend fun loadAll(): List<Contact> {
        loads++
        return contacts
    }
}
