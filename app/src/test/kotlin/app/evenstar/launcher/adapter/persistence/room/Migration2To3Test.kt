package app.evenstar.launcher.adapter.persistence.room

import android.content.Context
import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import app.evenstar.launcher.adapter.persistence.room.EvenstarDatabase.Companion.evenstar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class Migration2To3Test {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val file = context.getDatabasePath("migration-test.db")
    private var db: EvenstarDatabase? = null

    private fun migrated(): EvenstarDatabase {
        createFromSchema(
            file,
            2,
            "INSERT INTO favorite_profile (id, name, days, start_minute, end_minute, enabled) " +
                "VALUES ($DEFAULT_PROFILE_ID, 'Tous les jours', 127, 0, 0, 1)",
            "INSERT INTO favorite (profile_id, added_at, package, activity, profile) " +
                "VALUES ($DEFAULT_PROFILE_ID, 1000, 'pkg.a', 'Main', 'PERSONAL')"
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
    fun `favorites survive and default keywords exist after migration 2 to 3`() = runTest {
        val db = migrated()

        assertEquals(
            listOf("pkg.a"),
            RoomFavoriteStore(db.favoriteDao()).favorites(DEFAULT_PROFILE_ID).first()
                .map { it.key.packageName }
        )
        assertEquals(
            listOf("m", "w", "y"),
            RoomKeywordStore(db.searchDao()).keywords.first().map { it.keyword }
        )
        assertEquals(emptyList<String>(), RoomSearchHistoryStore(db.searchDao()).recent(5))
    }
}
