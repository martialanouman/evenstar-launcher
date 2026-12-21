package app.evenstar.domain.contracts

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.favorites.Favorite
import app.evenstar.domain.favorites.FavoriteStore
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Contrat de [FavoriteStore], exécuté contre le fake et contre Room. Profils 1 et 2 existants. */
abstract class FavoriteStoreContract {
    protected abstract fun newStore(): FavoriteStore

    private val t0 = Instant.parse("2026-12-01T10:00:00Z")
    private val a = AppKey("pkg.a", "Main", UserProfileKind.PERSONAL)
    private val b = AppKey("pkg.b", "Main", UserProfileKind.PERSONAL)
    private val aWork = a.copy(profile = UserProfileKind.WORK)

    @Test
    fun `added favorite is listed`() = runTest {
        val store = newStore()
        store.add(a, 1, t0)

        assertEquals(listOf(Favorite(a, 1, t0)), store.favorites(1).first())
    }

    @Test
    fun `adding twice keeps one`() = runTest {
        val store = newStore()
        store.add(a, 1, t0)
        store.add(a, 1, t0.plusSeconds(60))

        assertEquals(listOf(Favorite(a, 1, t0)), store.favorites(1).first())
    }

    @Test
    fun `remove only affects that profile`() = runTest {
        val store = newStore()
        store.add(a, 1, t0)
        store.add(a, 2, t0)

        store.remove(a, 1)

        assertEquals(emptyList<Favorite>(), store.favorites(1).first())
        assertEquals(listOf(Favorite(a, 2, t0)), store.favorites(2).first())
    }

    @Test
    fun `removePackage removes from all profiles`() = runTest {
        val store = newStore()
        store.add(a, 1, t0)
        store.add(aWork, 1, t0)
        store.add(a, 2, t0)
        store.add(b, 1, t0)

        store.removePackage("pkg.a")

        assertEquals(listOf(b), store.favorites(1).first().map { it.key })
        assertEquals(emptyList<Favorite>(), store.favorites(2).first())
    }
}
