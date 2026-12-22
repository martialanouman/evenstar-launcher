package app.evenstar.launcher.adapter.pause

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.EvenstarRules
import app.evenstar.launcher.MainActivity
import app.evenstar.launcher.R
import java.time.Instant

/** Fin de session : notification « Fermer » (retour à l'accueil) ou « 5 minutes de plus ». */
class PauseReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val key = AlarmPauseReminder.keyOf(intent) ?: return
        val minutes = intent.getIntExtra(AlarmPauseReminder.EXTRA_MINUTES, 0)
        val notifications = context.getSystemService(NotificationManager::class.java)
        when (intent.action) {
            ACTION_REMIND -> if (
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                notifications.createNotificationChannel(channel(context))
                notifications.notify(notificationId(key), notification(context, key, minutes))
            }
            ACTION_EXTEND -> {
                notifications.cancel(notificationId(key))
                val extension = EvenstarRules.PAUSE_EXTENSION
                AlarmPauseReminder(context).schedule(
                    key,
                    Instant.now() + extension,
                    minutes + extension.toMinutes().toInt()
                )
            }
        }
    }

    private fun notification(context: Context, key: AppKey, minutes: Int): Notification {
        val label = label(context, key.packageName)
        // Revenir à l'accueil d'Evenstar laisse l'app en arrière-plan : c'est « fermer ».
        val home = PendingIntent.getActivity(
            context,
            notificationId(key),
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra(EXTRA_NOTIFICATION, notificationId(key)),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val extend = PendingIntent.getBroadcast(
            context,
            0,
            AlarmPauseReminder.intent(context, key, ACTION_EXTEND)
                .putExtra(AlarmPauseReminder.EXTRA_MINUTES, minutes),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_pause_reminder)
            .setContentTitle(context.getString(R.string.reminder_title, minutes, label))
            .setContentText(context.getString(R.string.reminder_text))
            .setCategory(Notification.CATEGORY_REMINDER)
            .setContentIntent(home)
            .setAutoCancel(true)
            .addAction(
                Notification.Action.Builder(
                    null,
                    context.getString(R.string.reminder_close, label),
                    home
                ).build()
            )
            .addAction(
                Notification.Action.Builder(null, context.getString(R.string.reminder_more), extend)
                    .build()
            )
            .build()
    }

    private fun channel(context: Context) = NotificationChannel(
        CHANNEL,
        context.getString(R.string.reminder_channel),
        NotificationManager.IMPORTANCE_HIGH
    )

    private fun label(context: Context, pkg: String): String = try {
        val pm = context.packageManager
        pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
    } catch (_: PackageManager.NameNotFoundException) {
        pkg
    }

    private fun notificationId(key: AppKey) = key.hashCode()

    companion object {
        /** Un bouton d'action ne retire pas la notification : l'accueil le fait en s'ouvrant. */
        fun dismissFrom(context: Context, intent: Intent) {
            if (!intent.hasExtra(EXTRA_NOTIFICATION)) return
            context.getSystemService(NotificationManager::class.java)
                .cancel(intent.getIntExtra(EXTRA_NOTIFICATION, 0))
        }

        private const val EXTRA_NOTIFICATION = "pause_notification"
        internal const val ACTION_REMIND = "app.evenstar.launcher.pause.REMIND"
        internal const val ACTION_EXTEND = "app.evenstar.launcher.pause.EXTEND"
        private const val CHANNEL = "pause_end"
    }
}
