package app.evenstar.domain.profiles

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.Clock
import app.evenstar.domain.favorites.FavoriteStore
import kotlinx.coroutines.flow.first

/** Enregistre un profil et fait correspondre ses favoris à [favoriteKeys]. Rend son id. */
class SaveProfile(
    private val profiles: ProfileStore,
    private val favorites: FavoriteStore,
    private val clock: Clock
) {
    suspend operator fun invoke(profile: FavoriteProfile, favoriteKeys: Set<AppKey>): Long {
        val id = profiles.save(profile)
        val current = favorites.favorites(id).first().map { it.key }.toSet()
        (current - favoriteKeys).forEach { favorites.remove(it, id) }
        (favoriteKeys - current).forEach { favorites.add(it, id, clock.now()) }
        return id
    }
}
