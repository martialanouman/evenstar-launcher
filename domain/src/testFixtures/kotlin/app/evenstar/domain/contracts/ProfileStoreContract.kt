package app.evenstar.domain.contracts

import app.evenstar.domain.fakes.InMemoryProfileStore
import app.evenstar.domain.profiles.FavoriteProfile
import app.evenstar.domain.profiles.ProfileStore
import java.time.DayOfWeek
import java.time.LocalTime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Contrat de [ProfileStore], exécuté contre le fake et contre Room. */
abstract class ProfileStoreContract {
    protected abstract fun newStore(): ProfileStore

    private val evening = FavoriteProfile(
        0,
        "Soir",
        setOf(DayOfWeek.MONDAY, DayOfWeek.SUNDAY),
        LocalTime.of(19, 0),
        LocalTime.of(2, 30),
        enabled = true
    )

    @Test
    fun `default profile exists`() = runTest {
        assertEquals(listOf(InMemoryProfileStore.DEFAULT), newStore().profiles().first())
    }

    @Test
    fun `new profile gets an id and is listed`() = runTest {
        val store = newStore()
        val id = store.save(evening)

        assertEquals(
            listOf(InMemoryProfileStore.DEFAULT, evening.copy(id = id)),
            store.profiles().first()
        )
    }

    @Test
    fun `saving an existing profile replaces it`() = runTest {
        val store = newStore()
        val id = store.save(evening)
        store.save(evening.copy(id = id, name = "Nuit", enabled = false))

        assertEquals("Nuit", store.profiles().first().single { it.id == id }.name)
    }

    @Test
    fun `delete removes the profile`() = runTest {
        val store = newStore()
        store.delete(store.save(evening))

        assertEquals(listOf(InMemoryProfileStore.DEFAULT), store.profiles().first())
    }
}
