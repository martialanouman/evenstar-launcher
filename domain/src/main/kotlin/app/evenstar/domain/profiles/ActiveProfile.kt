package app.evenstar.domain.profiles

import app.evenstar.domain.common.Clock
import app.evenstar.domain.settings.Settings
import app.evenstar.domain.settings.SettingsStore
import java.time.LocalDateTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Profil de favoris en cours : recalculé à chaque [refresh] (retour sur l'accueil). */
class ActiveProfile(
    private val store: ProfileStore,
    private val settings: SettingsStore,
    private val clock: Clock
) {
    private val refreshes = MutableStateFlow(0)

    val profile: Flow<FavoriteProfile> =
        combine(store.profiles(), settings.settings, refreshes) { profiles, s, _ ->
            resolve(profiles, s)
        }
            .distinctUntilChanged()

    /** « Changer selon l'horaire ». */
    val automatic: Flow<Boolean> = settings.settings.map {
        it.profilesAutomatic
    }.distinctUntilChanged()

    suspend fun id(): Long = profile.first().id

    fun refresh() = refreshes.update { it + 1 }

    /** Choix par la pastille : tient jusqu'au prochain changement de plage. */
    suspend fun choose(profileId: Long) {
        val profiles = store.profiles().first()
        settings.update {
            it.copy(manualProfile = ActiveProfileResolver.choose(profiles, profileId, now()))
        }
    }

    /** Couper « Changer selon l'horaire » garde le profil en cours. */
    suspend fun setAutomatic(on: Boolean) {
        val profiles = store.profiles().first()
        settings.update { s ->
            val pinned = if (on) {
                s.manualProfile
            } else {
                ActiveProfileResolver.choose(profiles, resolve(profiles, s).id, now())
            }
            s.copy(profilesAutomatic = on, manualProfile = pinned)
        }
    }

    private fun resolve(profiles: List<FavoriteProfile>, s: Settings): FavoriteProfile {
        val manual = s.manualProfile
        if (!s.profilesAutomatic && manual != null) {
            profiles.find { it.id == manual.profileId }?.let { return it }
        }
        return ActiveProfileResolver.resolve(profiles, now(), manual)
    }

    private fun now() = LocalDateTime.ofInstant(clock.now(), clock.zone())
}
