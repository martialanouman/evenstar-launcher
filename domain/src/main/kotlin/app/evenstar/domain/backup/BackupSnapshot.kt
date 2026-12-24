package app.evenstar.domain.backup

import app.evenstar.domain.favorites.Favorite
import app.evenstar.domain.pause.PauseRule
import app.evenstar.domain.profiles.FavoriteProfile
import app.evenstar.domain.search.keywords.Keyword
import app.evenstar.domain.settings.Settings

/** Ce que contient une sauvegarde : ni historique, ni compteurs, ni notifications, ni contacts. */
data class BackupSnapshot(
    val settings: Settings,
    val profiles: List<FavoriteProfile>,
    val favorites: List<Favorite>,
    val pauseRules: List<PauseRule>,
    val keywords: List<Keyword>
)

sealed interface DecodeResult {
    data class Ok(val snapshot: BackupSnapshot) : DecodeResult

    data class UnsupportedVersion(val version: Int) : DecodeResult

    data object Corrupt : DecodeResult
}

interface BackupCodec {
    fun encode(snapshot: BackupSnapshot): String

    fun decode(json: String): DecodeResult
}

/** Fichier choisi par l'utilisateur (Storage Access Framework). */
interface BackupFile {
    suspend fun write(uri: String, content: String)

    /** Lève une exception si le fichier ne peut pas être lu. */
    suspend fun read(uri: String): String
}

/** Remplace toutes les données sauvegardées ; en cas d'échec, rien n'a changé. */
interface BackupWriter {
    suspend fun replaceAll(snapshot: BackupSnapshot)
}
