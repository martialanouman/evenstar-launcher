package app.evenstar.launcher.adapter.safety

import android.content.Context
import android.os.StrictMode
import app.evenstar.domain.safety.CrashLog
import java.time.Instant

/**
 * Journal en SharedPreferences avec `commit()` synchrone : le processus meurt juste après
 * l'écriture depuis le handler de plantage, une écriture asynchrone serait perdue.
 */
class SharedPrefsCrashLog(context: Context) : CrashLog {
    private val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    override fun crashes(): List<Instant> = diskAllowed {
        prefs.getString(KEY, null)
            ?.split(SEPARATOR)
            ?.map { Instant.ofEpochMilli(it.toLong()) }
            .orEmpty()
    }

    override fun append(t: Instant) = diskAllowed {
        val all = crashes().map { it.toEpochMilli() } + t.toEpochMilli()
        prefs.edit().putString(KEY, all.joinToString(SEPARATOR)).commit()
        Unit
    }

    override fun clear() = diskAllowed {
        prefs.edit().clear().commit()
        Unit
    }

    // Exception assumée à la règle « pas de disque sur le fil principal » : quelques octets,
    // lus au démarrage et écrits pendant un plantage, où rien d'asynchrone ne survit.
    private fun <T> diskAllowed(block: () -> T): T {
        val policy = StrictMode.allowThreadDiskWrites()
        return try {
            block()
        } finally {
            StrictMode.setThreadPolicy(policy)
        }
    }

    private companion object {
        const val FILE = "crash_log"
        const val KEY = "crashes"
        const val SEPARATOR = ","
    }
}
