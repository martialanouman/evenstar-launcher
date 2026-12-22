package app.evenstar.launcher.adapter.notifications

import android.app.NotificationManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import app.evenstar.launcher.EvenstarApplication

/** Accès aux notifications, accordé dans les réglages d'Android. Rien n'est écrit sur le disque. */
class EvenstarNotificationListener : NotificationListenerService() {
    private val feed get() = (application as EvenstarApplication).container.notificationFeed

    override fun onListenerConnected() {
        val rankings = currentRanking
        feed.connect(
            ::cancelNotification,
            activeNotifications.orEmpty().mapNotNull {
                posted(it, rankings)
            }
        )
    }

    override fun onListenerDisconnected() = feed.disconnect()

    override fun onNotificationPosted(sbn: StatusBarNotification, rankingMap: RankingMap) =
        feed.post(sbn.key, posted(sbn, rankingMap))

    override fun onNotificationRemoved(sbn: StatusBarNotification, rankingMap: RankingMap) =
        feed.remove(sbn.key)

    private fun posted(sbn: StatusBarNotification, rankings: RankingMap?): Posted? {
        val ranking = Ranking()
        val ranked = rankings?.getRanking(sbn.key, ranking) == true
        val item = NotificationMapper.map(
            sbn,
            importanceHigh = ranked && ranking.importance >= NotificationManager.IMPORTANCE_HIGH,
            conversation = ranked && ranking.isConversation
        ) ?: return null
        val notification = sbn.notification
        return Posted(
            item,
            notification.contentIntent,
            NotificationMapper.replyAction(notification)
        )
    }
}
