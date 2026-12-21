package app.evenstar.launcher.adapter.persistence.room

import android.content.Context
import androidx.room3.Room
import androidx.room3.useReaderConnection
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import app.evenstar.launcher.adapter.persistence.room.EvenstarDatabase.Companion.evenstar
import java.io.File
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Base v1 créée depuis le schéma exporté, puis ouverte par Room en v2 : Room valide le schéma
 * migré à l'ouverture. (MigrationTestHelper lit les schémas dans les assets de l'APK de test,
 * que Robolectric ne charge pas.)
 */
@RunWith(RobolectricTestRunner::class)
class Migration1To2Test {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val file = context.getDatabasePath("migration-test.db")
    private val a = AppKey("pkg.a", "Main", UserProfileKind.PERSONAL)
    private var db: EvenstarDatabase? = null

    private fun createVersion1() {
        val schema = JSONObject(File(SCHEMAS, "1.json").readText()).getJSONObject("database")
        val entities = schema.getJSONArray("entities")
        file.parentFile!!.mkdirs()
        AndroidSQLiteDriver().open(file.path).apply {
            for (i in 0 until entities.length()) {
                val entity = entities.getJSONObject(i)
                val table = entity.getString("tableName")
                execSQL(entity.getString("createSql").replace("\${TABLE_NAME}", table))
                val indices = entity.optJSONArray("indices") ?: continue
                for (j in 0 until indices.length()) {
                    execSQL(
                        indices.getJSONObject(
                            j
                        ).getString("createSql").replace("\${TABLE_NAME}", table)
                    )
                }
            }
            execSQL(
                "INSERT INTO launch_event (at, package, activity, profile) " +
                    "VALUES (1000, 'pkg.a', 'Main', 'PERSONAL')"
            )
            execSQL("PRAGMA user_version = 1")
            close()
        }
    }

    private fun migrated(): EvenstarDatabase {
        createVersion1()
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

    private companion object {
        val SCHEMAS =
            File("schemas/app.evenstar.launcher.adapter.persistence.room.EvenstarDatabase")
    }
}
