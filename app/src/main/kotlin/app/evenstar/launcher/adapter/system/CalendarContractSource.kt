package app.evenstar.launcher.adapter.system

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract.Attendees
import android.provider.CalendarContract.Instances
import app.evenstar.domain.calendar.CalendarEvent
import app.evenstar.domain.calendar.CalendarSource
import app.evenstar.domain.common.Clock
import app.evenstar.domain.permissions.PermissionStatus
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/** Occurrences des agendas affichés, sans les invitations refusées. */
class CalendarContractSource(
    private val context: Context,
    private val io: CoroutineDispatcher,
    private val clock: Clock
) : CalendarSource {
    override fun permission() =
        if (context.checkSelfPermission(Manifest.permission.READ_CALENDAR) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            PermissionStatus.GRANTED
        } else {
            PermissionStatus.DENIED
        }

    override suspend fun events(from: Instant, within: Duration): List<CalendarEvent> =
        withContext(io) {
            val uri = Instances.CONTENT_URI.buildUpon().let {
                ContentUris.appendId(it, from.toEpochMilli())
                ContentUris.appendId(it, (from + within).toEpochMilli())
            }.build()
            val events = mutableListOf<CalendarEvent>()
            context.contentResolver.query(
                uri,
                arrayOf(Instances.TITLE, Instances.BEGIN, Instances.END, Instances.ALL_DAY),
                "${Instances.VISIBLE} = 1 AND ${Instances.SELF_ATTENDEE_STATUS} != ?",
                arrayOf(Attendees.ATTENDEE_STATUS_DECLINED.toString()),
                null
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    val allDay = cursor.getInt(3) == 1
                    events += CalendarEvent(
                        cursor.getString(0).orEmpty(),
                        instant(cursor.getLong(1), allDay),
                        instant(cursor.getLong(2), allDay),
                        allDay
                    )
                }
            }
            events
        }

    /** Android range les journées entières à minuit UTC : on les ramène à minuit local. */
    private fun instant(millis: Long, allDay: Boolean): Instant {
        val instant = Instant.ofEpochMilli(millis)
        if (!allDay) return instant
        return instant.atZone(ZoneOffset.UTC).toLocalDate().atStartOfDay(clock.zone()).toInstant()
    }
}
