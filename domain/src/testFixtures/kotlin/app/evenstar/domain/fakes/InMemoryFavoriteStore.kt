package app.evenstar.domain.fakes

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.favorites.Favorite
import app.evenstar.domain.favorites.FavoriteStore
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class InMemoryFavoriteStore : FavoriteStore {
    val all = MutableStateFlow<List<Favorite>>(emptyList())

    override fun favorites(profileId: Long): Flow<List<Favorite>> =
        all.map { favs -> favs.filter { it.profileId == profileId } }

    override suspend fun add(key: AppKey, profileId: Long, at: Instant) = all.update { favs ->
        if (favs.any { it.key == key && it.profileId == profileId }) {
            favs
        } else {
            favs +
                Favorite(key, profileId, at)
        }
    }

    override suspend fun remove(key: AppKey, profileId: Long) =
        all.update { favs -> favs.filterNot { it.key == key && it.profileId == profileId } }

    override suspend fun removePackage(pkg: String) =
        all.update { favs -> favs.filterNot { it.key.packageName == pkg } }
}
