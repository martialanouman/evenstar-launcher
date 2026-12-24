package app.evenstar.launcher.adapter.persistence.room

import androidx.room3.withWriteTransaction
import app.evenstar.domain.backup.BackupSnapshot
import app.evenstar.domain.backup.BackupWriter
import app.evenstar.domain.favorites.FavoriteStore
import app.evenstar.domain.pause.PauseRuleStore
import app.evenstar.domain.profiles.ProfileStore
import app.evenstar.domain.search.keywords.KeywordStore
import app.evenstar.domain.settings.SettingsStore

class RoomBackupWriter(
    private val db: EvenstarDatabase,
    private val profiles: ProfileStore,
    private val favorites: FavoriteStore,
    private val pauseRules: PauseRuleStore,
    private val keywords: KeywordStore,
    private val settings: SettingsStore
) : BackupWriter {
    /**
     * Une seule transaction Room : un échec n'en laisse rien. Les réglages (DataStore) suivent une
     * fois la base écrite ; ils ne peuvent pas entrer dans la transaction.
     */
    override suspend fun replaceAll(snapshot: BackupSnapshot) {
        db.withWriteTransaction {
            db.profileDao().deleteAll()
            db.pauseDao().deleteAllRules()
            db.searchDao().deleteAllKeywords()
            snapshot.profiles.forEach { profiles.save(it) }
            snapshot.favorites.forEach { favorites.add(it.key, it.profileId, it.addedAt) }
            snapshot.pauseRules.forEach { pauseRules.set(it) }
            snapshot.keywords.forEach { keywords.save(it) }
        }
        // Le premier lancement est un état de l'appareil, pas une donnée de la sauvegarde.
        settings.update { snapshot.settings.copy(onboardingDone = it.onboardingDone) }
    }
}
