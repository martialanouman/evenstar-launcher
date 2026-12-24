package app.evenstar.domain.backup

import app.evenstar.domain.common.Clock
import app.evenstar.domain.favorites.FavoriteStore
import app.evenstar.domain.pause.PauseRuleStore
import app.evenstar.domain.profiles.ProfileStore
import app.evenstar.domain.search.keywords.KeywordStore
import app.evenstar.domain.settings.SettingsStore
import java.time.LocalDate
import kotlinx.coroutines.flow.first

class ExportBackup(
    private val settings: SettingsStore,
    private val profiles: ProfileStore,
    private val favorites: FavoriteStore,
    private val pauseRules: PauseRuleStore,
    private val keywords: KeywordStore,
    private val codec: BackupCodec,
    private val file: BackupFile,
    private val clock: Clock
) {
    suspend operator fun invoke(uri: String) {
        val allProfiles = profiles.profiles().first()
        val snapshot = BackupSnapshot(
            settings.settings.first(),
            allProfiles,
            allProfiles.flatMap { favorites.favorites(it.id).first() },
            pauseRules.rules.first(),
            keywords.keywords.first()
        )
        file.write(uri, codec.encode(snapshot))
    }

    /** « evenstar-2026-12-21.json », à la date du téléphone. */
    fun suggestedName(): String = "evenstar-${LocalDate.ofInstant(clock.now(), clock.zone())}.json"
}
