package app.evenstar.domain.search.contacts

import app.evenstar.domain.fakes.FakeContactsSource
import app.evenstar.domain.fakes.InMemorySettingsStore
import app.evenstar.domain.permissions.PermissionStatus
import app.evenstar.domain.search.ContactResult
import app.evenstar.domain.settings.Settings
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ContactSearchProviderTest {
    private val awa = Contact(1, "Awa Koné", "+225 07 00 00 00 01")
    private val koffi = Contact(2, "Koffi Yao", "+225 05 00 00 00 02")
    private val source = FakeContactsSource(listOf(awa, koffi))

    private fun provider(optIn: Boolean = true) =
        ContactSearchProvider(source, InMemorySettingsStore(Settings(contactsOptIn = optIn)))

    @Test
    fun `contacts are found by name`() = runTest {
        val results = provider().search("kof")

        assertEquals(listOf(koffi), results.map { (it as ContactResult).contact })
    }

    @Test
    fun `same name and number from two accounts shows once`() = runTest {
        val copy = awa.copy(id = 3)
        val provider = ContactSearchProvider(
            FakeContactsSource(listOf(awa, copy)),
            InMemorySettingsStore(Settings(contactsOptIn = true))
        )

        assertEquals(listOf(awa), provider.search("awa").map { (it as ContactResult).contact })
    }

    @Test
    fun `provider loads contacts once per search session`() = runTest {
        val provider = provider()

        provider.search("a")
        provider.search("aw")
        provider.search("awa")
        assertEquals(1, source.loads)

        provider.search("")
        provider.search("k")
        assertEquals(2, source.loads)
    }

    @Test
    fun `opt-in off returns nothing`() = runTest {
        assertEquals(emptyList<Any>(), provider(optIn = false).search("awa"))
        assertEquals(0, source.loads)
    }

    @Test
    fun `permission denied returns nothing without reading contacts`() = runTest {
        source.permission = PermissionStatus.DENIED

        assertEquals(emptyList<Any>(), provider().search("awa"))
        assertEquals(0, source.loads)
    }
}
