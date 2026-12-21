package app.evenstar.domain.favorites

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.InMemoryFavoriteStore
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import java.time.Instant
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RemoveFavoriteTest {
    private val store = InMemoryFavoriteStore()
    private val key = AppKey("pkg.a", "Main", UserProfileKind.PERSONAL)
    private val window = EvenstarRules.UNDO_WINDOW.toMillis()

    private suspend fun favoriteKeys() = store.all.value.map { it.key }

    @Test
    fun `remove is applied after 5 s`() = runTest {
        store.add(key, DEFAULT_PROFILE_ID, Instant.EPOCH)
        val remove = RemoveFavorite(store, this)

        remove(key)
        advanceTimeBy(window - 1)
        assertEquals(key, remove.pending.value)
        assertEquals(listOf(key), favoriteKeys())

        advanceTimeBy(1)
        runCurrent()
        assertNull(remove.pending.value)
        assertEquals(emptyList<AppKey>(), favoriteKeys())
    }

    @Test
    fun `undo within 5 s keeps favorite`() = runTest {
        store.add(key, DEFAULT_PROFILE_ID, Instant.EPOCH)
        val remove = RemoveFavorite(store, this)

        remove(key)
        advanceTimeBy(window - 1)
        remove.undo()
        advanceTimeBy(window)

        assertNull(remove.pending.value)
        assertEquals(listOf(key), favoriteKeys())
    }
}
