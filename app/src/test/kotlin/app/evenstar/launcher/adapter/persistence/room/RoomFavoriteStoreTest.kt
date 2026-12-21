package app.evenstar.launcher.adapter.persistence.room

import androidx.room3.Room
import androidx.room3.executeSQL
import androidx.room3.useWriterConnection
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.contracts.FavoriteStoreContract
import app.evenstar.domain.favorites.FavoriteStore
import app.evenstar.launcher.adapter.persistence.room.EvenstarDatabase.Companion.evenstar
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RoomFavoriteStoreTest : FavoriteStoreContract() {
    private val db = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        EvenstarDatabase::class.java
    ).evenstar().build()

    override fun newStore(): FavoriteStore {
        // Le contrat utilise aussi le profil 2 ; le profil 1 est créé avec la base.
        runBlocking {
            db.useWriterConnection {
                it.executeSQL(
                    "INSERT INTO favorite_profile " +
                        "(id, name, days, start_minute, end_minute, enabled) " +
                        "VALUES (2, 'Soir', 127, 1140, 120, 1)"
                )
            }
        }
        return RoomFavoriteStore(db.favoriteDao())
    }

    @After
    fun close() = db.close()
}
