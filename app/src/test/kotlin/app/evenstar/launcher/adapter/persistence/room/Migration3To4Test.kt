package app.evenstar.launcher.adapter.persistence.room

import android.content.Context
import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.pause.PauseRule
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
class Migration3To4Test {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val file = context.getDatabasePath("migration-test.db")
    private var db: EvenstarDatabase? = null

    @After
    fun close() {
        db?.close()
        file.delete()
    }

    @Test
    fun `history survives and pause tables work after migration 3 to 4`() = runTest {
        createFromSchema(file, 3, "INSERT INTO search_history (text, at) VALUES ('meteo', 1000)")
        val db = Room.databaseBuilder(context, EvenstarDatabase::class.java, file.path)
            .evenstar()
            .build()
            .also { db = it }
        val rules = RoomPauseRuleStore(db.pauseDao())
        val rule = PauseRule(AppKey("pkg.a", "Main", UserProfileKind.PERSONAL), active = true)

        rules.set(rule)

        assertEquals(listOf("meteo"), RoomSearchHistoryStore(db.searchDao()).recent(5))
        assertEquals(listOf(rule), rules.rules.first())
        assertEquals(0, RoomPauseEventStore(db.pauseDao()).eventsSince(Instant.EPOCH).first().size)
    }
}
