package app.evenstar.domain.favorites

import app.evenstar.domain.apps.PackageCleaner
import app.evenstar.domain.common.AppKey
import java.time.Instant
import kotlinx.coroutines.flow.Flow

interface FavoriteStore : PackageCleaner {
    fun favorites(profileId: Long): Flow<List<Favorite>>

    /** Sans effet si l'app est déjà favorite dans ce profil. */
    suspend fun add(key: AppKey, profileId: Long, at: Instant)

    suspend fun remove(key: AppKey, profileId: Long)
}
