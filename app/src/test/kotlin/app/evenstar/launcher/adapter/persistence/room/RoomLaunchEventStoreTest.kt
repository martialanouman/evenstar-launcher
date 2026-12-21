package app.evenstar.launcher.adapter.persistence.room

import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.contracts.LaunchEventStoreContract
import app.evenstar.domain.usage.LaunchEventStore
import app.evenstar.launcher.adapter.persistence.room.EvenstarDatabase.Companion.evenstar
import org.junit.After
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RoomLaunchEventStoreTest : LaunchEventStoreContract() {
    private val db = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        EvenstarDatabase::class.java
    ).evenstar().build()

    override fun newStore(): LaunchEventStore = RoomLaunchEventStore(db.launchEventDao())

    @After
    fun close() = db.close()
}
