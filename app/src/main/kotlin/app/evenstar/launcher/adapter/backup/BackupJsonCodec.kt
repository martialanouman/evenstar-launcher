package app.evenstar.launcher.adapter.backup

import app.evenstar.domain.backup.BackupCodec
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
import org.json.JSONArray
import org.json.JSONObject

/**
 * JSON de la spec (§7.3), avec `org.json` d'Android : aucune bibliothèque en plus. Le choix manuel
 * de profil n'est pas sauvegardé : il ne vaut que pour le créneau où il a été fait.
 */
class BackupJsonCodec : BackupCodec {
    override fun encode(snapshot: BackupSnapshot): String = JSONObject()
        .put(VERSION, SCHEMA_VERSION)
        .put("settings", settings(snapshot.settings))
        .put("profiles", array(snapshot.profiles, ::profile))
        .put(
            "favorites",
            array(snapshot.favorites) {
                app(it.key).put("profileId", it.profileId).put("addedAt", it.addedAt.toEpochMilli())
            }
        )
        .put("pauseRules", array(snapshot.pauseRules) { app(it.key).put("active", it.active) })
        .put(
            "keywords",
            array(snapshot.keywords) {
                JSONObject().put(
                    "keyword",
                    it.keyword
                ).put("template", it.template).put("label", it.label)
            }
        )
        .toString()

    /** Toute erreur de forme ou de valeur rend le fichier illisible : rien n'est importé. */
    override fun decode(json: String): DecodeResult = runCatching {
        val root = JSONObject(json)
        val version = root.getInt(VERSION)
        if (version != SCHEMA_VERSION) return DecodeResult.UnsupportedVersion(version)
        DecodeResult.Ok(
            BackupSnapshot(
                settings(root.getJSONObject("settings")),
                root.getJSONArray("profiles").objects().map(::profile),
                root.getJSONArray("favorites").objects().map {
                    Favorite(
                        app(it),
                        it.getLong("profileId"),
                        Instant.ofEpochMilli(it.getLong("addedAt"))
                    )
                },
                root.getJSONArray("pauseRules").objects().map {
                    PauseRule(app(it), it.getBoolean("active"))
                },
                root.getJSONArray("keywords").objects().map {
                    Keyword(
                        it.getString("keyword"),
                        it.getString("template"),
                        it.getString("label")
                    )
                }
            )
        )
    }.getOrDefault(DecodeResult.Corrupt)

    private fun settings(s: Settings) = JSONObject()
        .put("theme", s.theme.name)
        .put("accent", s.accent.name)
        .put("wallpaper", s.wallpaper.name)
        .put("textScale", s.textScale.toDouble())
        .put("dockEnabled", s.dockEnabled)
        .put("historyEnabled", s.historyEnabled)
        .put("contactsOptIn", s.contactsOptIn)
        .put("systemSettingsOptIn", s.systemSettingsOptIn)
        .put("pauseBaseDelaySeconds", s.pauseBaseDelaySeconds)
        .put("pauseSchedule", s.pauseSchedule.name)
        .put("notificationPreviews", s.notificationPreviews)
        .put("profilesAutomatic", s.profilesAutomatic)
        .put("calendarOptIn", s.calendarOptIn)

    private fun settings(o: JSONObject) = Settings(
        theme = ThemeMode.valueOf(o.getString("theme")),
        accent = Accent.valueOf(o.getString("accent")),
        wallpaper = WallpaperMode.valueOf(o.getString("wallpaper")),
        textScale = o.getDouble("textScale").toFloat(),
        dockEnabled = o.getBoolean("dockEnabled"),
        historyEnabled = o.getBoolean("historyEnabled"),
        contactsOptIn = o.getBoolean("contactsOptIn"),
        systemSettingsOptIn = o.getBoolean("systemSettingsOptIn"),
        pauseBaseDelaySeconds = o.getInt("pauseBaseDelaySeconds"),
        pauseSchedule = PauseSchedule.valueOf(o.getString("pauseSchedule")),
        notificationPreviews = o.getBoolean("notificationPreviews"),
        profilesAutomatic = o.getBoolean("profilesAutomatic"),
        calendarOptIn = o.getBoolean("calendarOptIn")
    )

    private fun profile(p: FavoriteProfile) = JSONObject()
        .put("id", p.id)
        .put("name", p.name)
        .put("days", JSONArray(p.days.sorted().map { it.name }))
        .put("start", p.start.toString())
        .put("end", p.end.toString())
        .put("enabled", p.enabled)

    private fun profile(o: JSONObject): FavoriteProfile {
        val days = o.getJSONArray("days")
        return FavoriteProfile(
            o.getLong("id"),
            o.getString("name"),
            (0 until days.length()).map { DayOfWeek.valueOf(days.getString(it)) }.toSet(),
            LocalTime.parse(o.getString("start")),
            LocalTime.parse(o.getString("end")),
            o.getBoolean("enabled")
        )
    }

    private fun app(key: AppKey) = JSONObject()
        .put("package", key.packageName)
        .put("activity", key.activityName)
        .put("profile", key.profile.name)

    private fun app(o: JSONObject) = AppKey(
        o.getString("package"),
        o.getString("activity"),
        UserProfileKind.valueOf(o.getString("profile"))
    )

    private fun <T> array(items: List<T>, toJson: (T) -> JSONObject) = JSONArray(items.map(toJson))

    private fun JSONArray.objects() = (0 until length()).map { getJSONObject(it) }

    private companion object {
        const val VERSION = "schemaVersion"
        const val SCHEMA_VERSION = 1
    }
}
