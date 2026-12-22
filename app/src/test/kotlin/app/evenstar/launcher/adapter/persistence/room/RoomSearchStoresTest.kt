package app.evenstar.launcher.adapter.persistence.room

import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.contracts.KeywordStoreContract
import app.evenstar.domain.contracts.SearchHistoryStoreContract
import app.evenstar.domain.search.history.SearchHistoryStore
import app.evenstar.domain.search.keywords.KeywordStore
import app.evenstar.launcher.adapter.persistence.room.EvenstarDatabase.Companion.evenstar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private fun newDatabase() = Room.inMemoryDatabaseBuilder(
    ApplicationProvider.getApplicationContext(),
    EvenstarDatabase::class.java
).evenstar().build()

@RunWith(RobolectricTestRunner::class)
class RoomKeywordStoreTest : KeywordStoreContract() {
    private val db = newDatabase()

    override fun newStore(): KeywordStore = RoomKeywordStore(db.searchDao())

    @Test
    fun `new database comes with y, m and w`() = runTest {
        assertEquals(
            listOf("m", "w", "y"),
            newStore().keywords.first().map { it.keyword }
        )
    }

    @After
    fun close() = db.close()
}

@RunWith(RobolectricTestRunner::class)
class RoomSearchHistoryStoreTest : SearchHistoryStoreContract() {
    private val db = newDatabase()

    override fun newStore(): SearchHistoryStore = RoomSearchHistoryStore(db.searchDao())

    @After
    fun close() = db.close()
}
