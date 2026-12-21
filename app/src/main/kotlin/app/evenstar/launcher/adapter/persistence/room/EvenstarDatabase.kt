package app.evenstar.launcher.adapter.persistence.room

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver

@Database(
    entities = [LaunchEventEntity::class, FavoriteEntity::class, FavoriteProfileEntity::class],
    version = 2,
    exportSchema = true
)
abstract class EvenstarDatabase : RoomDatabase() {
    abstract fun launchEventDao(): LaunchEventDao

    abstract fun favoriteDao(): FavoriteDao

    companion object {
        fun build(context: Context): EvenstarDatabase =
            Room.databaseBuilder<EvenstarDatabase>(context, "evenstar.db").evenstar().build()

        /** Réglages communs à l'app et aux tests. */
        fun RoomDatabase.Builder<EvenstarDatabase>.evenstar() = setDriver(AndroidSQLiteDriver())
            .addMigrations(MIGRATION_1_2)
            .addCallback(SEED_DEFAULT_PROFILE)
    }
}
