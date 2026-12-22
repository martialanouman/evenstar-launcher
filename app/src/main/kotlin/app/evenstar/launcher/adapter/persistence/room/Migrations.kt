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

/** Mots-clés proposés d'office : y (YouTube), m (Maps), w (Wikipédia). */
private const val INSERT_DEFAULT_KEYWORDS =
    "INSERT OR IGNORE INTO search_keyword (keyword, template, label) VALUES " +
        "('y', 'https://www.youtube.com/results?search_query={q}', 'YouTube'), " +
        "('m', 'https://www.google.com/maps/search/?api=1&query={q}', 'Maps'), " +
        "('w', 'https://fr.wikipedia.org/w/index.php?search={q}', 'Wikipédia')"

/** v3 : mots-clés et historique de recherche. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `search_keyword` (`keyword` TEXT NOT NULL, " +
                "`template` TEXT NOT NULL, `label` TEXT NOT NULL, PRIMARY KEY(`keyword`))"
        )
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `search_history` (`text` TEXT NOT NULL, " +
                "`at` INTEGER NOT NULL, `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL)"
        )
        connection.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_search_history_text` " +
                "ON `search_history` (`text`)"
        )
        connection.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_search_history_at` ON `search_history` (`at`)"
        )
        connection.execSQL(INSERT_DEFAULT_KEYWORDS)
    }
}

/** v4 : règles et issues de la pause consciente. */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `pause_rule` (`active` INTEGER NOT NULL, " +
                "`package` TEXT NOT NULL, `activity` TEXT NOT NULL, `profile` TEXT NOT NULL, " +
                "PRIMARY KEY(`package`, `activity`, `profile`))"
        )
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `pause_event` (`at` INTEGER NOT NULL, " +
                "`outcome` TEXT NOT NULL, `intention` TEXT, `duration_minutes` INTEGER, " +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `package` TEXT NOT NULL, " +
                "`activity` TEXT NOT NULL, `profile` TEXT NOT NULL)"
        )
        connection.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_pause_event_at` ON `pause_event` (`at`)"
        )
    }
}

/** À la création d'une base neuve, le profil par défaut et les mots-clés existent déjà. */
val SEED_ON_CREATE = object : RoomDatabase.Callback() {
    override suspend fun onCreate(connection: SQLiteConnection) {
        connection.execSQL(INSERT_DEFAULT_PROFILE)
        connection.execSQL(INSERT_DEFAULT_KEYWORDS)
    }
}
