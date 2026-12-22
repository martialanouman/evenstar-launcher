package app.evenstar.launcher.adapter.persistence.room

import android.content.Context
import androidx.room3.Room
import androidx.room3.useReaderConnection
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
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
class Migration1To2Test {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val file = context.getDatabasePath("migration-test.db")
    private val a = AppKey("pkg.a", "Main", UserProfileKind.PERSONAL)
    private var db: EvenstarDatabase? = null

    private fun migrated(): EvenstarDatabase {
        createFromSchema(
            file,
            1,
            "INSERT INTO launch_event (at, package, activity, profile) " +
                "VALUES (1000, 'pkg.a', 'Main', 'PERSONAL')"
        )
        return Room.databaseBuilder(context, EvenstarDatabase::class.java, file.path)
            .evenstar()
            .build()
            .also { db = it }
    }

    @After
    fun close() {
        db?.close()
        file.delete()
    }

    @Test
    fun `launch events survive migration 1 to 2`() = runTest {
        val store = RoomLaunchEventStore(migrated().launchEventDao())

        assertEquals(listOf(a), store.recent(5).first())
    }

    @Test
    fun `default profile exists after migration`() = runTest {
        val query = "SELECT name FROM favorite_profile WHERE id = $DEFAULT_PROFILE_ID"
        val name = migrated().useReaderConnection { connection ->
            connection.usePrepared(query) { stmt ->
                stmt.step()
                stmt.getText(0)
            }
        }

        assertEquals("Tous les jours", name)
        // Un favori du profil par défaut respecte la clé étrangère.
        RoomFavoriteStore(db!!.favoriteDao()).add(a, DEFAULT_PROFILE_ID, Instant.EPOCH)
    }
}
