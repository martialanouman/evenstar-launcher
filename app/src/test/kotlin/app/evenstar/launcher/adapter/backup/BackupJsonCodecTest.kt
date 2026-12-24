package app.evenstar.launcher.adapter.backup

import app.evenstar.domain.backup.BackupSnapshot
import app.evenstar.domain.backup.DecodeResult
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.favorites.Favorite
import app.evenstar.domain.pause.PauseRule
import app.evenstar.domain.pause.PauseSchedule
import app.evenstar.domain.profiles.FavoriteProfile
import app.evenstar.domain.search.keywords.Keyword
import app.evenstar.domain.settings.Accent
import app.evenstar.domain.settings.Settings
import app.evenstar.domain.settings.ThemeMode
import app.evenstar.domain.settings.WallpaperMode
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BackupJsonCodecTest {
    private val codec = BackupJsonCodec()
    private val work = AppKey("pkg.slack", "Main", UserProfileKind.WORK)

    private val snapshot = BackupSnapshot(
        Settings(
            theme = ThemeMode.LIGHT,
            accent = Accent.SKY,
            wallpaper = WallpaperMode.LIVING,
            textScale = 1.15f,
            dockEnabled = false,
            historyEnabled = false,
            contactsOptIn = true,
            systemSettingsOptIn = true,
            pauseBaseDelaySeconds = 10,
            pauseSchedule = PauseSchedule.EVENING,
            notificationPreviews = true,
            profilesAutomatic = false,
            calendarOptIn = true
        ),
        listOf(
            FavoriteProfile(
                1,
                "Tous les jours",
                DayOfWeek.entries.toSet(),
                LocalTime.MIDNIGHT,
                LocalTime.MIDNIGHT,
                true
            ),
            FavoriteProfile(
                4,
                "Travail",
                setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY),
                LocalTime.of(8, 30),
                LocalTime.of(18, 0),
                false
            )
        ),
        listOf(Favorite(work, 4, Instant.ofEpochMilli(1_766_000_000_000))),
        listOf(PauseRule(work, active = false)),
        listOf(Keyword("y", "https://youtube.com/results?search_query={q}", "YouTube"))
    )

    @Test
    fun `round trip keeps everything`() {
        assertEquals(DecodeResult.Ok(snapshot), codec.decode(codec.encode(snapshot)))
    }

    @Test
    fun `export excludes history, counters and notifications`() {
        val json = codec.encode(snapshot)

        assertEquals(
            setOf("schemaVersion", "settings", "profiles", "favorites", "pauseRules", "keywords"),
            JSONObject(json).keys().asSequence().toSet()
        )
        listOf("launch_event", "search_history").forEach { assertFalse(it, it in json) }
    }

    @Test
    fun `corrupt json gives Corrupt`() {
        assertEquals(DecodeResult.Corrupt, codec.decode("{\"schemaVersion\": 1, \"profiles\": ["))
        assertEquals(DecodeResult.Corrupt, codec.decode("[]"))
    }

    @Test
    fun `empty file gives Corrupt`() {
        assertEquals(DecodeResult.Corrupt, codec.decode(""))
    }

    @Test
    fun `unknown value gives Corrupt`() {
        val json = codec.encode(snapshot).replace("\"LIGHT\"", "\"PURPLE\"")

        assertEquals(DecodeResult.Corrupt, codec.decode(json))
    }

    @Test
    fun `schemaVersion 2 gives UnsupportedVersion(2)`() {
        val json = codec.encode(snapshot).replace("\"schemaVersion\":1", "\"schemaVersion\":2")

        assertEquals(DecodeResult.UnsupportedVersion(2), codec.decode(json))
    }
}
