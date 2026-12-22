package app.evenstar.launcher.adapter.persistence.room

import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.contracts.PauseEventStoreContract
import app.evenstar.domain.contracts.PauseRuleStoreContract
import app.evenstar.domain.pause.PauseEventStore
import app.evenstar.domain.pause.PauseRuleStore
import app.evenstar.launcher.adapter.persistence.room.EvenstarDatabase.Companion.evenstar
import org.junit.After
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private fun newDatabase() = Room.inMemoryDatabaseBuilder(
    ApplicationProvider.getApplicationContext(),
    EvenstarDatabase::class.java
).evenstar().build()

@RunWith(RobolectricTestRunner::class)
class RoomPauseRuleStoreTest : PauseRuleStoreContract() {
    private val db = newDatabase()

    override fun newStore(): PauseRuleStore = RoomPauseRuleStore(db.pauseDao())

    @After
    fun close() = db.close()
}

@RunWith(RobolectricTestRunner::class)
class RoomPauseEventStoreTest : PauseEventStoreContract() {
    private val db = newDatabase()

    override fun newStore(): PauseEventStore = RoomPauseEventStore(db.pauseDao())

    @After
    fun close() = db.close()
}
