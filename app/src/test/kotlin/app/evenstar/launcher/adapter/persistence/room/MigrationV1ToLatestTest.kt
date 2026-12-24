package app.evenstar.launcher.adapter.persistence.room

import android.content.Context
import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.launcher.adapter.persistence.room.EvenstarDatabase.Companion.evenstar
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Une base de la toute première version, ouverte par l'app actuelle : toutes les migrations d'affilée. */
@RunWith(RobolectricTestRunner::class)
class MigrationV1ToLatestTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val file = context.getDatabasePath("migration-test.db")
    private var db: EvenstarDatabase? = null

    @After
    fun close() {
        db?.close()
        file.delete()
    }

    @Test
    fun `launch counters survive every migration from version 1`() = runTest {
        val launch = "INSERT INTO launch_event (at, package, activity, profile) VALUES "
        createFromSchema(
            file,
            1,
            "$launch(1000, 'pkg.a', 'Main', 'PERSONAL')",
            "$launch(2000, 'pkg.a', 'Main', 'PERSONAL')",
            "$launch(3000, 'pkg.a', 'Main', 'PERSONAL')",
            "$launch(4000, 'pkg.b', 'Main', 'WORK')"
        )
        val db = Room.databaseBuilder(context, EvenstarDatabase::class.java, file.path)
            .evenstar()
            .build()
            .also { db = it }

        val scores = RoomLaunchEventStore(db.launchEventDao()).scoresSince(Instant.EPOCH).first()

        assertEquals(3, scores[AppKey("pkg.a", "Main", UserProfileKind.PERSONAL)])
        assertEquals(1, scores[AppKey("pkg.b", "Main", UserProfileKind.WORK)])
    }
}
