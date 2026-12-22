package app.evenstar.launcher.adapter.pause

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.launcher.MainActivity
import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class PauseReminderTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val alarms = shadowOf(context.getSystemService(AlarmManager::class.java))
    private val notifications = shadowOf(context.getSystemService(NotificationManager::class.java))
    private val key = AppKey("pkg.facebook", "Main", UserProfileKind.PERSONAL)
    private val reminder = AlarmPauseReminder(context)

    @Before
    fun grantNotifications() =
        shadowOf(context as Application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

    private fun fireAlarm() {
        val alarm = alarms.peekNextScheduledAlarm()!!
        alarm.operation!!.send()
        shadowOf(android.os.Looper.getMainLooper()).idle()
    }

    @Test
    fun `alarm is exact at the end of the session`() {
        val at = Instant.now() + Duration.ofMinutes(10)

        reminder.schedule(key, at)

        val alarm = alarms.peekNextScheduledAlarm()
        assertNotNull(alarm)
        assertEquals(at.toEpochMilli(), alarm!!.triggerAtMs)
        assertEquals(AlarmManager.RTC_WAKEUP, alarm.type)
        assertTrue(alarm.isAllowWhileIdle)
    }

    @Test
    fun `a new session replaces the previous alarm of the same app`() {
        reminder.schedule(key, Instant.now() + Duration.ofMinutes(5))
        reminder.schedule(key, Instant.now() + Duration.ofMinutes(20))

        assertEquals(1, alarms.scheduledAlarms.size)
    }

    @Test
    fun `receiver posts notification with minutes and app name`() {
        reminder.schedule(key, Instant.now() + Duration.ofMinutes(10))

        fireAlarm()

        val posted = notifications.allNotifications.single()
        assertEquals("10 minutes sur pkg.facebook", shadowOf(posted).contentTitle)
        assertEquals(2, posted.actions.size)
        assertEquals("Fermer pkg.facebook", posted.actions[0].title)
        assertEquals("5 minutes de plus", posted.actions[1].title)
    }

    @Test
    fun `close action opens home and clears the reminder`() {
        reminder.schedule(key, Instant.now() + Duration.ofMinutes(10))
        fireAlarm()
        val close = shadowOf(notifications.allNotifications.single().actions[0].actionIntent)

        Robolectric.buildActivity(MainActivity::class.java, close.savedIntent).setup()

        assertTrue(close.isActivityIntent)
        assertEquals(0, notifications.allNotifications.size)
    }

    @Test
    fun `five more minutes reschedules and clears the notification`() {
        reminder.schedule(key, Instant.now() + Duration.ofMinutes(10))
        fireAlarm()
        // L'alarme est à la milliseconde près.
        val before = Instant.now().truncatedTo(ChronoUnit.MILLIS)

        notifications.allNotifications.single().actions[1].actionIntent.send()
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertEquals(0, notifications.allNotifications.size)
        val next = Instant.ofEpochMilli(alarms.peekNextScheduledAlarm()!!.triggerAtMs)
        assertTrue(Duration.between(before, next) >= Duration.ofMinutes(5))
        fireAlarm()
        assertEquals(
            "15 minutes sur pkg.facebook",
            shadowOf(notifications.allNotifications.single()).contentTitle
        )
    }
}
