package app.evenstar.launcher.adapter.persistence.room

import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.contracts.ProfileStoreContract
import app.evenstar.domain.fakes.InMemoryProfileStore
import app.evenstar.domain.profiles.ProfileStore
import app.evenstar.launcher.adapter.persistence.room.EvenstarDatabase.Companion.evenstar
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RoomProfileStoreTest : ProfileStoreContract() {
    private val db = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        EvenstarDatabase::class.java
    ).evenstar().build()

    override fun newStore(): ProfileStore = RoomProfileStore(db.profileDao())

    @Test
    fun `deleting a profile removes its favorites`() = runTest {
        val profiles = newStore()
        val favorites = RoomFavoriteStore(db.favoriteDao())
        val id = profiles.save(InMemoryProfileStore.DEFAULT.copy(id = 0, name = "Soir"))
        favorites.add(AppKey("pkg.a", "Main", UserProfileKind.PERSONAL), id, Instant.EPOCH)

        profiles.delete(id)

        assertEquals(emptyList<Any>(), favorites.favorites(id).first())
    }

    @After
    fun close() = db.close()
}
