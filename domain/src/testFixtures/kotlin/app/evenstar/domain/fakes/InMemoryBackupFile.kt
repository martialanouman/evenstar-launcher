package app.evenstar.domain.fakes

import app.evenstar.domain.backup.BackupFile
import java.io.IOException

class InMemoryBackupFile : BackupFile {
    val files = mutableMapOf<String, String>()

    override suspend fun write(uri: String, content: String) {
        files[uri] = content
    }

    override suspend fun read(uri: String) = files[uri] ?: throw IOException("absent : $uri")
}
