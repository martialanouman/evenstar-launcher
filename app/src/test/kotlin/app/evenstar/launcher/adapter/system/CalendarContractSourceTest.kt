package app.evenstar.launcher.adapter.system

import android.Manifest
import android.app.Application
import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.provider.CalendarContract
import android.provider.CalendarContract.Instances
import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.calendar.CalendarEvent
import app.evenstar.domain.fakes.FakeClock
import app.evenstar.domain.permissions.PermissionStatus
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class CalendarContractSourceTest {
    private val context: Application = ApplicationProvider.getApplicationContext()
    private val paris = ZoneId.of("Europe/Paris")
    private val source =
        CalendarContractSource(context, Dispatchers.Unconfined, FakeClock(Instant.EPOCH, paris))
    private val from = Instant.parse("2026-12-21T09:00:00Z")

    /** Fournisseur d'agenda simulé : rend [rows] et garde la dernière requête. */
    class FakeCalendarProvider : ContentProvider() {
        override fun onCreate() = true

        override fun query(
            uri: Uri,
            projection: Array<out String>?,
            selection: String?,
            selectionArgs: Array<out String>?,
            sortOrder: String?
        ): Cursor {
            lastUri = uri
            return MatrixCursor(projection).apply { rows.forEach { addRow(it) } }
        }

        override fun getType(uri: Uri): String? = null

        override fun insert(uri: Uri, values: ContentValues?): Uri? = null

        override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) = 0

        override fun update(
            uri: Uri,
            values: ContentValues?,
            selection: String?,
            selectionArgs: Array<out String>?
        ) = 0

        companion object {
            /** Colonnes : titre, début, fin, journée entière. */
            var rows: List<Array<Any?>> = emptyList()
            var lastUri: Uri? = null
        }
    }

    private fun provide(vararg rows: Array<Any?>) {
        FakeCalendarProvider.rows = rows.toList()
        Robolectric.buildContentProvider(FakeCalendarProvider::class.java)
            .create(CalendarContract.AUTHORITY)
    }

    @Test
    fun `permission follows Android`() {
        assertEquals(PermissionStatus.DENIED, source.permission())

        shadowOf(context).grantPermissions(Manifest.permission.READ_CALENDAR)

        assertEquals(PermissionStatus.GRANTED, source.permission())
    }

    @Test
    fun `instances of the window are queried`() = runTest {
        provide()

        source.events(from, Duration.ofHours(24))

        val segments = FakeCalendarProvider.lastUri!!.pathSegments
        assertEquals(Instances.CONTENT_URI.pathSegments, segments.dropLast(2))
        assertEquals(
            listOf(from.toEpochMilli(), (from + Duration.ofHours(24)).toEpochMilli()),
            segments.takeLast(2).map(String::toLong)
        )
    }

    @Test
    fun `timed event is read as is`() = runTest {
        val start = Instant.parse("2026-12-21T13:30:00Z")
        val end = Instant.parse("2026-12-21T14:30:00Z")
        provide(arrayOf("Dentiste", start.toEpochMilli(), end.toEpochMilli(), 0))

        assertEquals(listOf(CalendarEvent("Dentiste", start, end, false)), source.events(from, DAY))
    }

    @Test
    fun `all-day event starts at local midnight`() = runTest {
        // Android range les journées entières à minuit UTC.
        val start = Instant.parse("2026-12-21T00:00:00Z")
        val end = Instant.parse("2026-12-22T00:00:00Z")
        provide(arrayOf("Congé", start.toEpochMilli(), end.toEpochMilli(), 1))

        assertEquals(
            listOf(
                CalendarEvent(
                    "Congé",
                    Instant.parse("2026-12-20T23:00:00Z"),
                    Instant.parse("2026-12-21T23:00:00Z"),
                    true
                )
            ),
            source.events(from, DAY)
        )
    }

    @Test
    fun `untitled event keeps an empty title`() = runTest {
        provide(arrayOf(null, from.toEpochMilli(), from.toEpochMilli(), 0))

        assertEquals("", source.events(from, DAY).single().title)
    }

    private companion object {
        val DAY: Duration = Duration.ofHours(24)
    }
}
