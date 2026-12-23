package app.evenstar.launcher.adapter.persistence.room

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver

@Database(
    entities = [
        LaunchEventEntity::class,
        FavoriteEntity::class,
        FavoriteProfileEntity::class,
        KeywordEntity::class,
        SearchHistoryEntity::class,
        PauseRuleEntity::class,
        PauseEventEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class EvenstarDatabase : RoomDatabase() {
    abstract fun launchEventDao(): LaunchEventDao

    abstract fun favoriteDao(): FavoriteDao

    abstract fun profileDao(): ProfileDao

    abstract fun searchDao(): SearchDao

    abstract fun pauseDao(): PauseDao

    companion object {
        fun build(context: Context): EvenstarDatabase =
            Room.databaseBuilder<EvenstarDatabase>(context, "evenstar.db").evenstar().build()

        /** Réglages communs à l'app et aux tests. */
        fun RoomDatabase.Builder<EvenstarDatabase>.evenstar() = setDriver(AndroidSQLiteDriver())
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
            .addCallback(SEED_ON_CREATE)
    }
}
