package app.evenstar.launcher.adapter.persistence.room

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.favorites.Favorite
import app.evenstar.domain.favorites.FavoriteStore
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomFavoriteStore(private val dao: FavoriteDao) : FavoriteStore {
    override fun favorites(profileId: Long): Flow<List<Favorite>> =
        dao.favorites(profileId).map { rows ->
            rows.map { Favorite(it.key.toKey(), it.profileId, Instant.ofEpochMilli(it.addedAt)) }
        }

    override suspend fun add(key: AppKey, profileId: Long, at: Instant) =
        dao.insert(FavoriteEntity(key.toColumns(), profileId, at.toEpochMilli()))

    override suspend fun remove(key: AppKey, profileId: Long) =
        dao.delete(FavoriteEntity(key.toColumns(), profileId, addedAt = 0))

    override suspend fun removePackage(pkg: String) = dao.deletePackage(pkg)
}
