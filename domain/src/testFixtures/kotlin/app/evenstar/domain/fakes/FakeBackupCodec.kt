package app.evenstar.domain.fakes

import app.evenstar.domain.backup.BackupCodec
import app.evenstar.domain.backup.BackupSnapshot
import app.evenstar.domain.backup.DecodeResult

/** Garde les instantanés en mémoire ; « v2 » est une version future, le reste est illisible. */
class FakeBackupCodec : BackupCodec {
    private val snapshots = mutableListOf<BackupSnapshot>()

    override fun encode(snapshot: BackupSnapshot): String {
        snapshots += snapshot
        return "snapshot-${snapshots.lastIndex}"
    }

    override fun decode(json: String): DecodeResult = when {
        json == "v2" -> DecodeResult.UnsupportedVersion(2)
        json.startsWith("snapshot-") ->
            snapshots.getOrNull(json.removePrefix("snapshot-").toInt())
                ?.let { DecodeResult.Ok(it) }
                ?: DecodeResult.Corrupt
        else -> DecodeResult.Corrupt
    }
}
