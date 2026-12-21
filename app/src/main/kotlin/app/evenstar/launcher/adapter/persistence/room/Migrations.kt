package app.evenstar.launcher.adapter.persistence.room

import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID

/** Profil « Tous les jours » : 7 jours, 00:00–00:00. */
private const val INSERT_DEFAULT_PROFILE =
    "INSERT OR IGNORE INTO favorite_profile (id, name, days, start_minute, end_minute, enabled) " +
        "VALUES ($DEFAULT_PROFILE_ID, 'Tous les jours', 127, 0, 0, 1)"

/** v2 : favoris et profils de favoris. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `favorite_profile` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`name` TEXT NOT NULL, `days` INTEGER NOT NULL, `start_minute` INTEGER NOT NULL, " +
                "`end_minute` INTEGER NOT NULL, `enabled` INTEGER NOT NULL)"
        )
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `favorite` (" +
                "`profile_id` INTEGER NOT NULL, `added_at` INTEGER NOT NULL, " +
                "`package` TEXT NOT NULL, `activity` TEXT NOT NULL, `profile` TEXT NOT NULL, " +
                "PRIMARY KEY(`package`, `activity`, `profile`, `profile_id`), " +
                "FOREIGN KEY(`profile_id`) REFERENCES `favorite_profile`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE )"
        )
        connection.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_favorite_profile_id` ON `favorite` (`profile_id`)"
        )
        connection.execSQL(INSERT_DEFAULT_PROFILE)
    }
}

/** À la création d'une base neuve, le profil par défaut existe déjà. */
val SEED_DEFAULT_PROFILE = object : RoomDatabase.Callback() {
    override suspend fun onCreate(connection: SQLiteConnection) =
        connection.execSQL(INSERT_DEFAULT_PROFILE)
}
