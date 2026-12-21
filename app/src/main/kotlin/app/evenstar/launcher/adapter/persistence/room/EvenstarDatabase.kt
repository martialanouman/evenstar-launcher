package app.evenstar.launcher.adapter.persistence.room

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver

@Database(entities = [LaunchEventEntity::class], version = 1, exportSchema = true)
abstract class EvenstarDatabase : RoomDatabase() {
    abstract fun launchEventDao(): LaunchEventDao

    companion object {
        fun build(context: Context): EvenstarDatabase =
            Room.databaseBuilder<EvenstarDatabase>(context, "evenstar.db")
                .setDriver(AndroidSQLiteDriver())
                .build()
    }
}
