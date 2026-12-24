package app.evenstar.domain.backup

import app.evenstar.domain.apps.AppCatalog
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID

/** Ce que le fichier apporte, une fois les apps absentes retirées. */
data class ReplaceSummary(
    val favorites: Int,
    val profiles: Int,
    val pauseRules: Int,
    val keywords: Int
)

data class ImportPlan(
    val snapshot: BackupSnapshot,
    val replaces: ReplaceSummary,
    val missingApps: Int
)

sealed interface PlanResult {
    data class Ready(val plan: ImportPlan) : PlanResult

    data class UnsupportedVersion(val version: Int) : PlanResult

    data object Corrupt : PlanResult
}

class PlanImport(
    private val file: BackupFile,
    private val codec: BackupCodec,
    private val catalog: AppCatalog
) {
    suspend operator fun invoke(uri: String): PlanResult {
        // Fichier illisible ou disparu : on refuse sans rien toucher.
        val json = runCatching { file.read(uri) }.getOrNull() ?: return PlanResult.Corrupt
        return when (val decoded = codec.decode(json)) {
            DecodeResult.Corrupt -> PlanResult.Corrupt
            is DecodeResult.UnsupportedVersion -> PlanResult.UnsupportedVersion(decoded.version)
            is DecodeResult.Ok -> plan(decoded.snapshot)
        }
    }

    private fun plan(snapshot: BackupSnapshot): PlanResult {
        if (snapshot.profiles.none { it.id == DEFAULT_PROFILE_ID }) return PlanResult.Corrupt
        val installed = catalog.apps.value.map { it.key }.toSet()
        val profileIds = snapshot.profiles.map { it.id }.toSet()
        val favorites = snapshot.favorites.filter { it.profileId in profileIds }
        val missing = (favorites.map { it.key } + snapshot.pauseRules.map { it.key })
            .filterNot { it in installed }
            .toSet()
        val kept = snapshot.copy(
            // Le choix manuel valait pour un créneau passé : l'horaire reprend la main.
            settings = snapshot.settings.copy(manualProfile = null),
            favorites = favorites.filter { it.key in installed },
            pauseRules = snapshot.pauseRules.filter { it.key in installed }
        )
        return PlanResult.Ready(
            ImportPlan(
                kept,
                ReplaceSummary(
                    kept.favorites.size,
                    kept.profiles.size,
                    kept.pauseRules.size,
                    kept.keywords.size
                ),
                missing.size
            )
        )
    }
}
