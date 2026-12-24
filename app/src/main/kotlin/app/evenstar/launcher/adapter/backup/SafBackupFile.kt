package app.evenstar.launcher.adapter.backup

import android.content.Context
import androidx.core.net.toUri
import app.evenstar.domain.backup.BackupFile
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/** Fichier choisi dans le sélecteur d'Android (`ACTION_CREATE_DOCUMENT` / `ACTION_OPEN_DOCUMENT`). */
class SafBackupFile(private val context: Context, private val io: CoroutineDispatcher) :
    BackupFile {
    override suspend fun write(uri: String, content: String) = withContext(io) {
        // « wt » : un fichier existant est remplacé, pas complété.
        val stream = context.contentResolver.openOutputStream(uri.toUri(), "wt")
            ?: throw IOException("écriture impossible : $uri")
        stream.bufferedWriter().use { it.write(content) }
    }

    override suspend fun read(uri: String): String = withContext(io) {
        val stream = context.contentResolver.openInputStream(uri.toUri())
            ?: throw IOException("lecture impossible : $uri")
        stream.bufferedReader().use { it.readText() }
    }
}
