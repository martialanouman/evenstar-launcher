package app.evenstar.domain.fakes

import app.evenstar.domain.common.Clock
import app.evenstar.domain.profiles.ActiveProfile
import app.evenstar.domain.profiles.DEFAULT_PROFILE_ID
import app.evenstar.domain.profiles.FavoriteProfile
import app.evenstar.domain.profiles.ProfileStore
import app.evenstar.domain.settings.SettingsStore
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class InMemoryProfileStore(vararg extra: FavoriteProfile) : ProfileStore {
    val all = MutableStateFlow(listOf(DEFAULT) + extra)

    override fun profiles() = all

    override suspend fun save(profile: FavoriteProfile): Long {
        val id = if (profile.id == 0L) all.value.maxOf { it.id } + 1 else profile.id
        all.update { list ->
            (list.filterNot { it.id == id } + profile.copy(id = id)).sortedBy { it.id }
        }
        return id
    }

    override suspend fun delete(id: Long) = all.update { list -> list.filterNot { it.id == id } }

    companion object {
        /** Comme la ligne créée avec la base Room. */
        val DEFAULT = FavoriteProfile(
            DEFAULT_PROFILE_ID,
            "Tous les jours",
            DayOfWeek.entries.toSet(),
            LocalTime.MIDNIGHT,
            LocalTime.MIDNIGHT,
            enabled = true
        )
    }
}

/** Profil actif hors de toute plage : toujours le profil par défaut, sauf [extra]. */
fun activeProfile(
    vararg extra: FavoriteProfile,
    clock: Clock = FakeClock(Instant.EPOCH),
    settings: SettingsStore = InMemorySettingsStore()
) = ActiveProfile(InMemoryProfileStore(*extra), settings, clock)
