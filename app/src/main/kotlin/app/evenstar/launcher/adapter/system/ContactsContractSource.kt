package app.evenstar.launcher.adapter.system

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract.CommonDataKinds.Phone
import app.evenstar.domain.permissions.PermissionStatus
import app.evenstar.domain.search.contacts.Contact
import app.evenstar.domain.search.contacts.ContactsSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/** Contacts du téléphone qui ont un numéro ; le numéro principal d'abord. */
class ContactsContractSource(private val context: Context, private val io: CoroutineDispatcher) :
    ContactsSource {
    override fun permission() =
        if (context.checkSelfPermission(Manifest.permission.READ_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            PermissionStatus.GRANTED
        } else {
            PermissionStatus.DENIED
        }

    override suspend fun loadAll(): List<Contact> = withContext(io) {
        val byContact = linkedMapOf<Long, Contact>()
        context.contentResolver.query(
            Phone.CONTENT_URI,
            arrayOf(Phone.CONTACT_ID, Phone.DISPLAY_NAME_PRIMARY, Phone.NUMBER),
            null,
            null,
            "${Phone.IS_SUPER_PRIMARY} DESC"
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val name = cursor.getString(1) ?: continue
                val number = cursor.getString(2) ?: continue
                val id = cursor.getLong(0)
                byContact.putIfAbsent(id, Contact(id, name, number))
            }
        }
        byContact.values.toList()
    }
}
