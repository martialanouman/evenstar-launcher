package app.evenstar.launcher.adapter.pause

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.pause.PauseReminderScheduler
import java.time.Duration
import java.time.Instant

/** Alarme exacte, même écran éteint, vers [PauseReminderReceiver]. Une alarme par app. */
class AlarmPauseReminder(private val context: Context) : PauseReminderScheduler {
    override fun schedule(key: AppKey, at: Instant) {
        val minutes = Duration.between(Instant.now(), at).plusSeconds(HALF_MINUTE).toMinutes()
        schedule(key, at, minutes.toInt())
    }

    /** [minutes] : durée totale de la session, pour le titre du rappel. */
    // USE_EXACT_ALARM est accordée à l'installation ; canScheduleExactAlarms() est vérifié.
    @SuppressLint("MissingPermission")
    internal fun schedule(key: AppKey, at: Instant, minutes: Int) {
        val alarms = context.getSystemService(AlarmManager::class.java)
        val operation = PendingIntent.getBroadcast(
            context,
            0,
            intent(
                context,
                key,
                PauseReminderReceiver.ACTION_REMIND
            ).putExtra(EXTRA_MINUTES, minutes),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        if (alarms.canScheduleExactAlarms()) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.toEpochMilli(), operation)
        } else {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.toEpochMilli(), operation)
        }
    }

    internal companion object {
        const val EXTRA_MINUTES = "minutes"
        private const val HALF_MINUTE = 30L
        private const val SCHEME = "evenstar-pause"

        /** L'URI distingue les apps : chaque app garde sa propre alarme. */
        fun intent(context: Context, key: AppKey, action: String): Intent =
            Intent(context, PauseReminderReceiver::class.java)
                .setAction(action)
                .setData(
                    Uri.Builder().scheme(SCHEME)
                        .authority(key.packageName)
                        .appendPath(key.activityName)
                        .appendPath(key.profile.name)
                        .build()
                )

        fun keyOf(intent: Intent): AppKey? {
            val uri = intent.data ?: return null
            val (activity, profile) = uri.pathSegments.takeIf { it.size == 2 } ?: return null
            val kind = UserProfileKind.entries.find { it.name == profile } ?: return null
            return AppKey(uri.authority ?: return null, activity, kind)
        }
    }
}
