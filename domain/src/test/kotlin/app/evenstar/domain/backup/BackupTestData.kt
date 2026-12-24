package app.evenstar.domain.backup

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.fakes.InMemoryProfileStore
import app.evenstar.domain.favorites.Favorite
import app.evenstar.domain.pause.PauseRule
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import app.evenstar.domain.search.keywords.Keyword
import app.evenstar.domain.settings.Accent
import app.evenstar.domain.settings.Settings
import java.time.Instant

internal fun key(name: String) = AppKey("pkg.$name", "Main", UserProfileKind.PERSONAL)

internal fun installed(vararg names: String) = names.map { InstalledApp(key(it), it) }

internal val evening = InMemoryProfileStore.DEFAULT.copy(id = 2, name = "Soir")

internal val snapshot = BackupSnapshot(
    Settings(accent = Accent.MINT),
    listOf(InMemoryProfileStore.DEFAULT, evening),
    listOf(
        Favorite(key("whatsapp"), DEFAULT_PROFILE_ID, Instant.EPOCH),
        Favorite(key("gmail"), DEFAULT_PROFILE_ID, Instant.EPOCH),
        Favorite(key("spotify"), 2, Instant.EPOCH)
    ),
    listOf(PauseRule(key("youtube"), active = true)),
    listOf(Keyword("y", "https://youtube.com/results?q={q}", "YouTube"))
)
